package no.uio.ifi.in2000.team5

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team5.data.avarages.WeatherRepo
import no.uio.ifi.in2000.team5.data.frost.FrostRepo
import no.uio.ifi.in2000.team5.model.FrostLocation.TSeries
import no.uio.ifi.in2000.team5.ui.frost.FrostViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test


class TestAsyncFrost {
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun testAsync() = runTest {
        //ARRANGE
        //create a mock of the FrostRepo and WeatherRepo
        //relaxed = true means that the mock will return default values for all functions
        val mockFrostRepo: FrostRepo = mockk(relaxed = true)
        val mockWeatherRepo: WeatherRepo = mockk(relaxed = true)

        //a test dispatcher lets us control when and how corutines run
        //we use it to control the delay of the coroutines
        val testDispatcher = StandardTestDispatcher(testScheduler)

        //we use the constructor to inject the mocks and dispatcher into the viewmodel
        //TODO: change the constructor in the viewmodel to fit this
        val viewModel = FrostViewModel(
            repo = mockFrostRepo,
            weatherRepo = mockWeatherRepo,
            ioDispatcher = testDispatcher
        )

        val location = "Oslo" //example location
        val expectedTime = 100L * 4 //example time 400ms

        //how FrostRepo should behave when its functions are called
        coEvery { mockFrostRepo.getWeatherByAdress(location) } coAnswers {
            delay(100L) //await 100ms to simulate a network call
            emptyList<TSeries>() //returns empty list because we are not testing the data
        }
        coEvery { mockFrostRepo.getMeanTemp(location) } coAnswers {
            delay(100L) //await 100ms to simulate a network call
            emptyList() //returns empty list because we are not testing the data
        }
        coEvery { mockFrostRepo.getMeanCloud(location) } coAnswers {
            delay(100L) //await 100ms to simulate a network call
            emptyList() //returns empty list because we are not testing the data
        }
        coEvery { mockFrostRepo.getMeanSnow(location) } coAnswers {
            delay(100L) //await 100ms to simulate a network call
            emptyList() //returns empty list because we are not testing the data
        }

        //make WeatherRepo.getMonthlyData return immediately with an empty list because we are not testing the data
        coEvery { mockWeatherRepo.getMonthlyData(any()) } returns emptyList()

        //ACT
        //testScheduler is a virtual time scheduler that allows us to control the passage of time in our tests
        //we use it to control the delay of the coroutines
        val start = testScheduler.currentTime //get the current time
        viewModel.getWeatherData()
        //advanseUntilIdle() will run all the coroutines that have been scheduled
        advanceUntilIdle()
        val elapsed = testScheduler.currentTime - start

        //ASSERT
        //we use assertTrue to check if the elapsed time is less than the expected time
        //the total time should be less than the sum of sequential delays (400ms) if they are run in parallel
        assertTrue(
            "Expected parallel execution < ${expectedTime}ms, but took ${elapsed}ms instead",
            elapsed < expectedTime
        )
    }
}
