package com.example.genaitraining.di

import com.apollographql.apollo.ApolloClient
import com.example.genaitraining.data.repository.HotelRepositoryImpl
import com.example.genaitraining.data.repository.LiftRepositoryImpl
import com.example.genaitraining.data.repository.TrailRepositoryImpl
import com.example.genaitraining.domain.repository.HotelRepository
import com.example.genaitraining.domain.repository.LiftRepository
import com.example.genaitraining.domain.repository.TrailRepository
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertSame
import org.junit.Test

class RepositoryModuleTest {

    private val module = object : RepositoryModule() {
        override fun bindLiftRepository(liftRepositoryImpl: LiftRepositoryImpl): LiftRepository = liftRepositoryImpl

        override fun bindTrailRepository(trailRepositoryImpl: TrailRepositoryImpl): TrailRepository = trailRepositoryImpl

        override fun bindHotelRepository(hotelRepositoryImpl: HotelRepositoryImpl): HotelRepository = hotelRepositoryImpl
    }

    @Test
    fun `bindLiftRepository should return lift repository implementation`() {
        val impl = LiftRepositoryImpl(mockk<ApolloClient>(), Dispatchers.Unconfined)

        assertSame(impl, module.bindLiftRepository(impl))
    }

    @Test
    fun `bindTrailRepository should return trail repository implementation`() {
        val impl = TrailRepositoryImpl(mockk<ApolloClient>(), Dispatchers.Unconfined)

        assertSame(impl, module.bindTrailRepository(impl))
    }

    @Test
    fun `bindHotelRepository should return hotel repository implementation`() {
        val impl = HotelRepositoryImpl(mockk<ApolloClient>())

        assertSame(impl, module.bindHotelRepository(impl))
    }
}
