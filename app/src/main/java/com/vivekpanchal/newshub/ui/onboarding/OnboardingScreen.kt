package com.vivekpanchal.newshub.ui.onboarding

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivekpanchal.newshub.R
import com.vivekpanchal.newshub.domain.model.Categories
import com.vivekpanchal.newshub.ui.common.TOPIC_TILE_MIN_WIDTH
import com.vivekpanchal.newshub.ui.common.TopicTile
import com.vivekpanchal.newshub.ui.theme.NewsHubColors
import com.vivekpanchal.newshub.ui.theme.NewsHubTheme
import com.vivekpanchal.newshub.ui.theme.PillShape
import com.vivekpanchal.newshub.ui.theme.Spacing
import com.vivekpanchal.newshub.ui.theme.newsHubSpring
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun OnboardingScreen(
    onNavigateToMain: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                OnboardingEffect.NavigateToMain -> onNavigateToMain()
                is OnboardingEffect.ShowMessage ->
                    Toast.makeText(context, effect.messageResId, Toast.LENGTH_SHORT).show()
            }
        }
    }

    OnboardingContent(state = state, onIntent = viewModel::setIntent)
}

@Composable
private fun OnboardingContent(state: OnboardingState, onIntent: (OnboardingIntent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NewsHubColors.Ink)
            .systemBarsPadding(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = TOPIC_TILE_MIN_WIDTH),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            contentPadding = PaddingValues(Spacing.lg),
            modifier = Modifier.weight(1f),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { OnboardingHeader() }
            itemsIndexed(Categories.ALL, key = { _, topic -> topic }) { index, topic ->
                val selected = topic in state.selectedChoices
                TopicTile(
                    topic = topic,
                    index = index,
                    onClick = { onIntent(OnboardingIntent.ToggleChoice(topic)) },
                    selected = selected,
                    dimmed = state.canProceed && !selected,
                    height = 112.dp,
                    modifier = Modifier.dealtIn(index),
                )
            }
        }
        OnboardingFooter(state = state, onConfirm = { onIntent(OnboardingIntent.ConfirmChoices) })
    }
}

/** Tiles are dealt onto the page one after another, once, when the screen first opens. */
@Composable
private fun Modifier.dealtIn(index: Int): Modifier {
    val startVisible = LocalInspectionMode.current
    val progress = remember { Animatable(if (startVisible) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index * 45L)
            progress.animateTo(1f, newsHubSpring())
        }
    }
    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 48.dp.toPx()
    }
}

@Composable
private fun OnboardingHeader() {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        modifier = Modifier.padding(top = Spacing.xl, bottom = Spacing.lg),
    ) {
        Text(
            text = stringResource(R.string.onboarding_title),
            color = NewsHubColors.TextDark,
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.onboarding_subtitle),
            color = NewsHubColors.TextDimDark,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** Progress plus the button, whose label counts down until it becomes the way in. */
@Composable
private fun OnboardingFooter(state: OnboardingState, onConfirm: () -> Unit) {
    val container by animateColorAsState(
        if (state.canProceed) NewsHubColors.Wave else NewsHubColors.SurfaceVariantDark,
        newsHubSpring(),
        label = "ctaContainer",
    )
    val content by animateColorAsState(
        if (state.canProceed) NewsHubColors.OnWave else NewsHubColors.TextDimDark,
        newsHubSpring(),
        label = "ctaContent",
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        modifier = Modifier.padding(Spacing.lg),
    ) {
        ChoiceProgress(chosen = state.selectedChoices.size, required = OnboardingState.REQUIRED_CHOICES)
        Button(
            onClick = onConfirm,
            shape = PillShape,
            colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            AnimatedContent(
                targetState = state.remainingChoices,
                transitionSpec = {
                    val up = if (targetState < initialState) 1 else -1
                    slideInVertically(newsHubSpring()) { up * it } + fadeIn() togetherWith
                        slideOutVertically(newsHubSpring()) { -up * it } + fadeOut()
                },
                label = "ctaLabel",
            ) { remaining ->
                Text(
                    text = if (remaining == 0) {
                        stringResource(R.string.onboarding_start)
                    } else {
                        pluralStringResource(R.plurals.onboarding_remaining, remaining, remaining)
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

/** One segment per required pick, filling from the left. */
@Composable
private fun ChoiceProgress(chosen: Int, required: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        repeat(required) { index ->
            val fill by animateFloatAsState(if (index < chosen) 1f else 0f, newsHubSpring(), label = "segment")
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(PillShape)
                    .background(NewsHubColors.OutlineDark),
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fill.coerceIn(0f, 1f))
                        .background(NewsHubColors.Wave),
                )
            }
        }
    }
}

// This screen commits to a single dark "wire desk" background (not the light/dark app theme), so
// a single @Preview is enough - a @PreviewLightDark pair would just render the same thing twice.
@Preview
@Composable
private fun OnboardingContentPreview() {
    NewsHubTheme {
        OnboardingContent(
            state = OnboardingState(selectedChoices = persistentListOf("Technology", "Science")),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun OnboardingContentReadyPreview() {
    NewsHubTheme {
        OnboardingContent(
            state = OnboardingState(selectedChoices = persistentListOf("Technology", "Science", "Travel")),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF15130F)
@Composable
private fun OnboardingHeaderPreview() {
    NewsHubTheme { OnboardingHeader() }
}

@Preview(showBackground = true, backgroundColor = 0xFF15130F)
@Composable
private fun OnboardingFooterPreview() {
    NewsHubTheme { OnboardingFooter(OnboardingState(persistentListOf("Technology")), onConfirm = {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF15130F)
@Composable
private fun ChoiceProgressPreview() {
    NewsHubTheme { ChoiceProgress(chosen = 2, required = 3) }
}
