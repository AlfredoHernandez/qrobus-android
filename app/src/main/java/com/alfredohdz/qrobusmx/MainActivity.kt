package com.alfredohdz.qrobusmx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.alfredohdz.qrobusmx.features.stationsearch.data.SampleStationCatalog
import com.alfredohdz.qrobusmx.features.stationsearch.domain.StationSearch
import com.alfredohdz.qrobusmx.ui.theme.QrobusMXTheme
import com.google.android.gms.maps.MapsInitializer

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    // The map buttons build camera updates, which fails until the Maps SDK is initialized.
    MapsInitializer.initialize(applicationContext)
    val stationCatalog = SampleStationCatalog()
    val stationSearch = StationSearch(stationCatalog)
    setContent {
      QrobusMXTheme {
        QrobusApp(stationCatalog, stationSearch)
      }
    }
  }
}
