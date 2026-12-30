package com.envyslxughter.arco.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.envyslxughter.arco.R

/**
 * Listen Together, shown as "coming soon": the party feature is not shipped in
 * this build (its hosted server belongs to Dial).
 */
@Composable
fun ListenTogetherComingSoon(contentPadding: PaddingValues) {
    Box(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
        Text(
            text = stringResource(R.string.listen_together_coming_soon),
            style = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}
