#if canImport(StripePaymentsUI)
import AVFoundation
import Shared
import StripeCore
import StripePayments
import StripePaymentsUI
import UIKit
import VisionKit

/// Runs the payments of the shared code with the Stripe SDK. Called on the main thread.
final class StripePaymentBridge: NSObject, StripeBridge {

    private var cardScanner: CardScanner?

    func start(publishableKey: String) {
        STPAPIClient.shared.publishableKey = publishableKey
    }

    func makeCardInput(onChange: @escaping (Any?) -> Void) -> UIView {
        MainActor.assumeIsolated {
            let field = CardField()
            field.delegate = field
            field.onChange = onChange
            field.postalCodeEntryEnabled = false
            field.borderWidth = 0
            field.font = .systemFont(ofSize: 14)
            return field
        }
    }

    func fillCardNumber(cardInput: UIView, number: String) {
        MainActor.assumeIsolated {
            guard let field = cardInput as? CardField else { return }
            let card = STPPaymentMethodCardParams()
            card.number = number
            field.paymentMethodParams = STPPaymentMethodParams(
                card: card,
                billingDetails: nil,
                metadata: nil
            )
            field.becomeFirstResponder()
        }
    }

    func createToken(card: Any, onResult: @escaping (String?, String?) -> Void) {
        guard let card = card as? STPCardParams else {
            onResult(nil, "The card is not valid")
            return
        }
        STPAPIClient.shared.createToken(withCard: card) { token, error in
            onResult(token?.tokenId, error?.localizedDescription)
        }
    }

    func handleNextAction(clientSecret: String, onResult: @escaping (PaymentResult) -> Void) {
        STPPaymentHandler.shared().handleNextAction(
            paymentIntentClientSecret: clientSecret,
            authenticationContext: self,
            returnURL: nil
        ) { status, _, error in
            switch status {
            case .succeeded:
                onResult(PaymentResult.Completed.shared)
            case .canceled:
                onResult(PaymentResult.Canceled.shared)
            case .failed:
                onResult(PaymentResult.Failed(message: error?.localizedDescription ?? ""))
            @unknown default:
                onResult(PaymentResult.Failed(message: ""))
            }
        }
    }

    func scanCard(onResult: @escaping (String) -> Void) {
        AVCaptureDevice.requestAccess(for: .video) { granted in
            guard granted else { return }
            DispatchQueue.main.async {
                let scanner = CardScanner(onResult: onResult)
                self.cardScanner = scanner
                scanner.present(from: topViewController())
            }
        }
    }
}

extension StripePaymentBridge: STPAuthenticationContext {
    func authenticationPresentingViewController() -> UIViewController {
        MainActor.assumeIsolated { topViewController() }
    }
}

/// The card field, which reports the card on every change.
private final class CardField: STPPaymentCardTextField, STPPaymentCardTextFieldDelegate {

    var onChange: ((Any?) -> Void)?

    func paymentCardTextFieldDidChange(_ textField: STPPaymentCardTextField) {
        guard textField.isValid else {
            onChange?(nil)
            return
        }
        let card = STPCardParams()
        card.number = textField.cardNumber
        card.expMonth = UInt(textField.expirationMonth)
        card.expYear = UInt(textField.expirationYear)
        card.cvc = textField.cvc
        onChange?(card)
    }
}

/// Reads a card number with the camera.
@MainActor
private final class CardScanner: NSObject, DataScannerViewControllerDelegate {

    private let onResult: (String) -> Void
    private var scanner: DataScannerViewController?

    init(onResult: @escaping (String) -> Void) {
        self.onResult = onResult
    }

    func present(from controller: UIViewController) {
        guard DataScannerViewController.isSupported, DataScannerViewController.isAvailable else { return }
        let scanner = DataScannerViewController(
            recognizedDataTypes: [.text()],
            qualityLevel: .accurate,
            recognizesMultipleItems: true,
            isHighlightingEnabled: true
        )
        scanner.delegate = self
        scanner.navigationItem.leftBarButtonItem = UIBarButtonItem(
            systemItem: .cancel,
            primaryAction: UIAction { [weak self] _ in self?.close() }
        )
        self.scanner = scanner
        controller.present(UINavigationController(rootViewController: scanner), animated: true) {
            try? scanner.startScanning()
        }
    }

    func dataScanner(
        _ dataScanner: DataScannerViewController,
        didAdd addedItems: [RecognizedItem],
        allItems: [RecognizedItem]
    ) {
        readCard(from: allItems)
    }

    func dataScanner(
        _ dataScanner: DataScannerViewController,
        didUpdate updatedItems: [RecognizedItem],
        allItems: [RecognizedItem]
    ) {
        readCard(from: allItems)
    }

    private func readCard(from items: [RecognizedItem]) {
        for item in items {
            guard case .text(let text) = item else { continue }
            for line in text.transcript.components(separatedBy: .newlines) {
                let number = line.filter { !$0.isWhitespace && $0 != "-" }
                if isCardNumber(number) {
                    close()
                    onResult(number)
                    return
                }
            }
        }
    }

    private func close() {
        scanner?.delegate = nil
        scanner?.stopScanning()
        scanner?.dismiss(animated: true)
        scanner = nil
    }
}

/// Checks the length and the check digit (Luhn).
private func isCardNumber(_ text: String) -> Bool {
    guard (13...19).contains(text.count), text.allSatisfy({ $0.isASCII && $0.isNumber }) else { return false }
    let digits = text.reversed().compactMap(\.wholeNumberValue)
    let sum = digits.enumerated().reduce(0) { sum, item in
        let (index, digit) = item
        guard index % 2 == 1 else { return sum + digit }
        return sum + (digit > 4 ? digit * 2 - 9 : digit * 2)
    }
    return sum % 10 == 0
}

@MainActor
private func topViewController() -> UIViewController {
    let window = UIApplication.shared.connectedScenes
        .compactMap { ($0 as? UIWindowScene)?.keyWindow }
        .first
    var controller = window?.rootViewController ?? UIViewController()
    while let presented = controller.presentedViewController {
        controller = presented
    }
    return controller
}
#endif
