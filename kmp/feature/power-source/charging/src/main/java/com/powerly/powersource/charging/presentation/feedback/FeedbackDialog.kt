package com.powerly.powersource.charging.presentation.feedback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.powerly.core.domain.model.ApiStatus
import com.powerly.ui.dialogs.MyBasicBottomSheet
import com.powerly.ui.dialogs.loading.LoadingDialog
import com.powerly.ui.dialogs.loading.rememberLoadingState
import com.powerly.ui.dialogs.message.MessageDialog
import com.powerly.ui.dialogs.message.rememberMessageState
import com.powerly.ui.dialogs.success.SuccessDialog
import com.powerly.ui.dialogs.success.rememberSuccessState
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel


@Composable
internal fun FeedbackDialog(
    viewModel: FeedbackViewModel = koinViewModel(),
    onDismiss: () -> Unit
) {
    val title = remember { viewModel.title }
    val coroutineScope = rememberCoroutineScope()
    val loadingState = rememberLoadingState()
    val successState = rememberSuccessState()
    val messageState = rememberMessageState()


    fun skipReview() {
        viewModel.skipReview()
        onDismiss()
    }

    fun submitReview(rating: Int, msg: String) {
        coroutineScope.launch {
            viewModel.submitReview(rating, msg).collect {
                loadingState.show = it is ApiStatus.Loading
                when (it) {
                    is ApiStatus.Success -> {
                        successState.show { onDismiss() }
                    }

                    is ApiStatus.Error -> {
                        messageState.show(it.msg)
                    }

                    else -> {}
                }
            }
        }
    }


    MyBasicBottomSheet(onDismiss = onDismiss) {
        LoadingDialog(state = loadingState)
        SuccessDialog(state = successState)
        MessageDialog(state = messageState)
        FeedbackScreenContent(
            title = title,
            reasonsFlow = viewModel.reviewOptions,
            onDone = ::submitReview,
            onSkip = ::skipReview
        )
    }
}
