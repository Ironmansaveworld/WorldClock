package com.example.worldclock.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.worldclock.R
import com.example.worldclock.data.City
import java.time.ZonedDateTime

@Composable
fun WorldClockScreen(viewModel: WorldClockViewModel = viewModel()) {
  val now by viewModel.now.collectAsStateWithLifecycle()
  val selectedCities by viewModel.selectedCities.collectAsStateWithLifecycle()
  var showAddCitySheet by rememberSaveable { mutableStateOf(false) }
  val addedIds = remember(selectedCities) { selectedCities.map(City::id).toSet() }

  WorldClockContent(
    now = now,
    selectedCities = selectedCities,
    onAddCityClick = { showAddCitySheet = true },
    onRemoveCity = viewModel::removeCity,
  )

  if (showAddCitySheet) {
    AddCitySheet(
      addedIds = addedIds,
      onDismissRequest = { showAddCitySheet = false },
      onAddCity = { cityId ->
        viewModel.addCity(cityId)
        showAddCitySheet = false
      },
    )
  }
}

@Composable
private fun WorldClockContent(
  now: ZonedDateTime,
  selectedCities: List<City>,
  onAddCityClick: () -> Unit,
  onRemoveCity: (String) -> Unit,
) {
  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = { AddCityBar(onClick = onAddCityClick) },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("city_list"),
      contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "local_clock") {
        LocalClockCard(now = now)
      }
      item(key = "city_list_header") {
        CityListHeader(count = selectedCities.size)
      }
      if (selectedCities.isEmpty()) {
        item(key = "empty_cities") {
          EmptyCities()
        }
      } else {
        items(items = selectedCities, key = { it.id }) { city ->
          CityCard(
            city = city,
            now = now,
            onRemove = { onRemoveCity(city.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun LocalClockCard(now: ZonedDateTime) {
  val colors = MaterialTheme.colorScheme
  val localZone = now.zone
  val localTimeStyle = TextStyle(
    fontSize = 68.sp,
    lineHeight = 72.sp,
    fontWeight = FontWeight.Light,
    letterSpacing = (-1.5).sp,
    fontFeatureSettings = "tnum",
  )
  val localSecondStyle = TextStyle(
    fontSize = 24.sp,
    lineHeight = 28.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.5.sp,
    fontFeatureSettings = "tnum",
  )

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = colors.surface,
    border = BorderStroke(1.dp, colors.outline),
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Medium,
          color = colors.primary,
          letterSpacing = 1.2.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.surfaceVariant,
        ) {
          Text(
            text = ClockFormat.utcOffsetLabel(localZone, now.toInstant()),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colors.primary,
            maxLines = 1,
          )
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = stringResource(R.string.local_time),
        style = MaterialTheme.typography.headlineSmall.copy(
          fontSize = 22.sp,
          lineHeight = 28.sp,
        ),
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = ClockFormat.dateLong(now),
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
        color = colors.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(16.dp))
      Row {
        Text(
          text = ClockFormat.hourMinute(now),
          modifier = Modifier
            .alignByBaseline()
            .testTag("local_time"),
          style = localTimeStyle,
          color = colors.onSurface,
          maxLines = 1,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = ClockFormat.second(now),
          modifier = Modifier.alignByBaseline(),
          style = localSecondStyle,
          color = colors.primary,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = localZone.id,
        style = MaterialTheme.typography.labelSmall,
        color = colors.onSurfaceVariant,
        letterSpacing = 0.3.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CityListHeader(count: Int) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = stringResource(R.string.city_list),
      style = MaterialTheme.typography.headlineSmall.copy(
        fontSize = 22.sp,
        lineHeight = 28.sp,
      ),
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.weight(1f))
    Text(
      text = stringResource(R.string.city_count, count),
      modifier = Modifier.testTag("city_count"),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun CityCard(
  city: City,
  now: ZonedDateTime,
  onRemove: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val cityNow = now.withZoneSameInstant(city.zone)
  val dayRelation = ClockFormat.dayRelation(cityNow.toLocalDate(), now.toLocalDate())
  val offsetRelation = ClockFormat.offsetRelation(city.zone, now.zone, now.toInstant())
  val removeDescription = stringResource(R.string.remove_city_description, city.name)
  val cityTimeStyle = TextStyle(
    fontSize = 36.sp,
    lineHeight = 40.sp,
    fontWeight = FontWeight.Light,
    letterSpacing = 0.3.sp,
    fontFeatureSettings = "tnum",
  )
  val citySecondStyle = TextStyle(
    fontSize = 17.sp,
    lineHeight = 22.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum",
  )

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("city_card_${city.id}"),
    shape = RoundedCornerShape(24.dp),
    color = colors.surface,
    border = BorderStroke(1.dp, colors.outline),
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = city.name,
              modifier = Modifier.weight(1f, fill = false),
              style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 20.sp,
                lineHeight = 26.sp,
              ),
              fontWeight = FontWeight.SemiBold,
              color = colors.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            DayBadge(dayRelation)
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = city.country,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        RemoveCityButton(
          description = removeDescription,
          testTag = "remove_city_${city.id}",
          onClick = onRemove,
        )
      }
      Spacer(modifier = Modifier.height(14.dp))
      Row {
        Text(
          text = ClockFormat.hourMinute(cityNow),
          modifier = Modifier.alignByBaseline(),
          style = cityTimeStyle,
          color = colors.onSurface,
          maxLines = 1,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = ClockFormat.second(cityNow),
          modifier = Modifier.alignByBaseline(),
          style = citySecondStyle,
          color = colors.primary,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "${ClockFormat.dateShort(cityNow)} · $offsetRelation",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
        color = colors.onSurfaceVariant,
        lineHeight = 19.sp,
      )
    }
  }
}

@Composable
private fun RemoveCityButton(
  description: String,
  testTag: String,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  Surface(
    onClick = onClick,
    modifier = Modifier
      .testTag(testTag)
      .semantics {
        contentDescription = description
        role = Role.Button
      },
    shape = RoundedCornerShape(12.dp),
    color = colors.surfaceVariant,
    contentColor = colors.primary,
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = stringResource(R.string.remove_city),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun DayBadge(text: String) {
  val colors = MaterialTheme.colorScheme
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = colors.surfaceVariant,
  ) {
    Text(
      text = text,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Medium,
      color = colors.primary,
      maxLines = 1,
    )
  }
}

@Composable
private fun EmptyCities() {
  val colors = MaterialTheme.colorScheme
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = colors.surface,
    border = BorderStroke(1.dp, colors.outline),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 24.dp, vertical = 36.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.empty_title),
        style = MaterialTheme.typography.titleMedium.copy(
          fontSize = 19.sp,
          lineHeight = 25.sp,
        ),
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.empty_hint),
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
        color = colors.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun AddCityBar(onClick: () -> Unit) {
  Surface(color = MaterialTheme.colorScheme.background) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
      Button(
        onClick = onClick,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("add_city_button"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        elevation = null,
      ) {
        Text(
          text = stringResource(R.string.add_city),
          style = MaterialTheme.typography.titleMedium.copy(
            fontSize = 15.sp,
            lineHeight = 20.sp,
          ),
          fontWeight = FontWeight.Medium,
        )
      }
    }
  }
}
