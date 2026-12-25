package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.ImeAction
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    errorMessage: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    textDirection: TextDirection? = null,
) {
    val language = LocalAppLanguage.current
    val displayedValue = if (language == AppLanguage.Arabic) value.toEasternDigits() else value.toWesternDigits()
    OutlinedTextField(
        value = displayedValue,
        onValueChange = {
            val normalized = if (language == AppLanguage.Arabic) it.toEasternDigits() else it.toWesternDigits()
            onValueChange(normalized)
        },
        modifier = modifier
            .heightIn(min = AppDimensions.inputHeight)
            .then(
                if (errorMessage != null) {
                    Modifier.semantics { error(errorMessage) }
                } else {
                    Modifier
                },
            ),
        textStyle = textDirection?.let { LocalTextStyle.current.copy(textDirection = it) } ?: LocalTextStyle.current,
        enabled = enabled,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        supportingText = (errorMessage ?: supportingText)?.let { { Text(it) } },
        isError = isError || errorMessage != null,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else Int.MAX_VALUE,
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(AppDimensions.smallIconSize),
                )
            }
        },
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
    )
}

@Composable
fun AppSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "بحث",
    enabled: Boolean = true,
) {
    AppTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        leadingIcon = Icons.Filled.Search,
        trailingIcon = if (query.isNotEmpty()) {
            {
                AppIconButton(
                    icon = Icons.Filled.Close,
                    contentDescription = "مسح البحث",
                    onClick = { onQueryChange("") },
                    enabled = enabled,
                )
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
    )
}