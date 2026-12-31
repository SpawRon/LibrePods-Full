package me.kavishdevar.librepods.presentation.screens.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.BuildConfig
import me.kavishdevar.librepods.R

@Composable
fun PrivacyPolicyPage(
    onForward: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier.background(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(42.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.privacy_page_updated),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PolicyHeading(R.string.privacy_page_overview)
            PolicyParagraph(R.string.privacy_page_purpose)
            PolicyParagraph(R.string.privacy_page_local_data)
            PolicyParagraph(R.string.privacy_page_recordings)
            PolicyParagraph(R.string.privacy_page_heart_rate)

            PolicyHeading(R.string.privacy_page_services)
            PolicyParagraph(R.string.privacy_page_recipients)

            PolicyHeading(R.string.email, subsection = true)
            PolicyParagraph(R.string.privacy_page_email)
            PolicyParagraph(R.string.privacy_page_email_review)

            PolicyHeading(R.string.discord, subsection = true)
            PolicyParagraph(R.string.privacy_page_discord)
            PolicyParagraph(R.string.privacy_page_discord_profile)

            PolicyHeading(R.string.github_issues, subsection = true)
            PolicyParagraph(R.string.privacy_page_issues)
            PolicyParagraph(R.string.privacy_page_issues_public)

            PolicyHeading(R.string.privacy_page_payments)
            if (BuildConfig.PLAY_BUILD) {
                PolicyHeading(R.string.privacy_page_play, subsection = true)
                PolicyParagraph(R.string.privacy_page_play_processing)
                PolicyParagraph(R.string.privacy_page_play_verification)
            } else {
                PolicyHeading(R.string.privacy_page_sponsors, subsection = true)
                PolicyParagraph(R.string.privacy_page_sponsorship)
                PolicyParagraph(R.string.privacy_page_sponsor_details)
            }

            PolicyHeading(R.string.contact)
            PolicyParagraph(R.string.privacy_page_questions)

            Button(
                onClick = onForward,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.i_agree),
                    style = MaterialTheme.typography.labelMediumEmphasized,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PolicyHeading(@StringRes id: Int, subsection: Boolean = false) {
    Text(
        text = stringResource(id),
        modifier = Modifier.semantics { heading() },
        style = if (subsection) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun PolicyParagraph(@StringRes id: Int) {
    Text(
        text = stringResource(id),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}
