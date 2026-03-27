package com.example.genaitraining.di

import com.apollographql.apollo.ApolloClient
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test

class NetworkModuleTest {

    @Test
    fun `provideApolloClient should build an Apollo client`() {
        val client: ApolloClient = NetworkModule.provideApolloClient()

        assertNotNull(client)
    }

    @Test
    fun `provideIoDispatcher should return io dispatcher`() {
        assertSame(Dispatchers.IO, NetworkModule.provideIoDispatcher())
    }
}
