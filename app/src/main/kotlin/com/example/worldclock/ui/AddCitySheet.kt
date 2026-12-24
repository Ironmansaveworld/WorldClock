package com.example.worldclock.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.worldclock.R
import com.example.worldclock.data.City
import com.example.worldclock.data.CityCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCitySheet(
  addedIds: Set<String>,
  onDismissRequest: () -> Unit,
  onAddCity: (String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var query by rememberSaveable { mutableStateOf("") }
  val results = remember(query) { CityCatalog.search(query) }
  val focusManager = LocalFocusManager.current
  val colors = MaterialTheme.colorScheme

  ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    containerColor = colors.surface,
    contentColor = colors.onSurface,
    scrimColor = Color.Black.copy(alpha = 0.72f),
    dragHandle = { BottomSheetDefaults.DragHandle(color = colors.outline) },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .fillMaxHeight(0.9f)
        .testTag("add_city_sheet"),
    ) {
      Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
          text = stringResource(R.string.add_city_title),
          style = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 22.sp,
            lineHeight = 28.sp,
          ),
          fontWeight = FontWeight.SemiBold,
          color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.add_city_subtitle),
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
          color = colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(18.dp))
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("city_search_field"),
          placeholder = {
            Text(
              text = stringResource(R.string.search_cities_hint),
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          trailingIcon = if (query.isNotEmpty()) {
            {
              TextButton(
                onClick = { query = "" },
                contentPadding = PaddingValues(horizontal = 8.dp),
              ) {
                Text(
                  text = stringResource(R.string.clear_search),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Medium,
                  color = colors.primary,
                )
              }
            }
          } else {
            null
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedContainerColor = colors.background,
            unfocusedContainerColor = colors.background,
            cursorColor = colors.primary,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outline,
            focusedPlaceholderColor = colors.onSurfaceVariant,
            unfocusedPlaceholderColor = colors.onSurfaceVariant,
          ),
          textStyle = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(10.dp))
      }

      if (results.isEmpty()) {
        EmptySearchResult(modifier = Modifier.weight(1f))
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .testTag("city_search_results"),
          contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 28.dp),
        ) {
          items(items = results, key = { it.id }) { city ->
            CityOption(
              city = city,
              added = city.id in addedIds,
              onClick = { onAddCity(city.id) },
            )
            HorizontalDivider(color = colors.outlineVariant)
          }
        }
      }
    }
  }
}

@Composable
private fun CityOption(
  city: City,
  added: Boolean,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val contentAlpha = if (added) 0.55f else 1f

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("city_option_${city.id}")
      .clickable(enabled = !added, role = Role.Button, onClick = onClick)
      .padding(vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = city.name,
        style = MaterialTheme.typography.titleMedium.copy(
          fontSize = 18.sp,
          lineHeight = 24.sp,
        ),
        fontWeight = FontWeight.Medium,
        color = colors.onSurface.copy(alpha = contentAlpha),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "${city.country} · ${city.englishName}",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
        color = colors.onSurfaceVariant.copy(alpha = contentAlpha),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    if (added) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.surfaceVariant,
      ) {
        Text(
          text = stringResource(R.string.city_added),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Medium,
          color = colors.primary,
        )
      }
    } else {
      Text(
        text = "＋",
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 26.sp),
        fontWeight = FontWeight.Medium,
        color = colors.primary,
      )
    }
  }
}

@Composable
private fun EmptySearchResult(modifier: Modifier = Modifier) {
  val colors = MaterialTheme.colorScheme
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.no_result_title),
      style = MaterialTheme.typography.titleMedium.copy(
        fontSize = 18.sp,
        lineHeight = 24.sp,
      ),
      fontWeight = FontWeight.SemiBold,
      color = colors.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.no_result_hint),
      style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
      color = colors.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}
