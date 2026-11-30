package com.alfredohdz.qrobusmx.features.map

import com.alfredohdz.qrobusmx.features.map.presentation.DowntownMapCamera
import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroAqueduct
import com.alfredohdz.qrobusmx.features.map.presentation.regions.queretaroDowntown
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DowntownMapCameraTest {

  @Test
  fun `Map camera starts on downtown Queretaro`() {
    val (sut, _) = makeSUT()

    assertEquals(queretaroDowntown, sut.initialRegion)
  }

  @Test
  fun `Init does not move the camera`() {
    val (_, camera) = makeSUT()

    assertEquals(0, camera.requestedRegions.size)
  }

  @Test
  fun `Recenter moves the camera to downtown Queretaro`() = runTest {
    val (sut, camera) = makeSUT()

    sut.recenter()

    assertEquals(listOf(queretaroDowntown), camera.requestedRegions)
  }

  @Test
  fun `Recenter moves the camera to downtown Queretaro every time it is called`() = runTest {
    val (sut, camera) = makeSUT()

    sut.recenter()
    sut.recenter()

    assertEquals(listOf(queretaroDowntown, queretaroDowntown), camera.requestedRegions)
  }

  @Test
  fun `Recenter returns to downtown Queretaro after the camera moves to another region`() = runTest {
    val (sut, camera) = makeSUT()
    sut.centerOnAqueduct()

    sut.recenter()

    assertEquals(listOf(queretaroAqueduct, queretaroDowntown), camera.requestedRegions)
  }

  @Test
  fun `Center on aqueduct moves the camera to the Queretaro aqueduct`() = runTest {
    val (sut, camera) = makeSUT()

    sut.centerOnAqueduct()

    assertEquals(listOf(queretaroAqueduct), camera.requestedRegions)
  }

  private fun makeSUT(): Pair<DowntownMapCamera, MapCameraSpy> {
    val camera = MapCameraSpy()
    val sut = DowntownMapCamera(camera)
    return sut to camera
  }
}
