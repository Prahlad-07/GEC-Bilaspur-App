/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-02
 */
package com.example.gecbadminapp.core.common

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ResourceTest {

    @Test
    fun valuesAreWrappedAfterAnInitialLoading() = runTest {
        val emissions = flowOf(1, 2).asResource().toList()

        assertEquals(
            listOf(Resource.Loading, Resource.Success(1), Resource.Success(2)),
            emissions
        )
    }

    @Test
    fun upstreamFailureBecomesAnErrorInsteadOfCrashing() = runTest {
        val failure = IllegalStateException("stream closed")
        val emissions = flow {
            emit(1)
            throw failure
        }.asResource().toList()

        assertEquals(3, emissions.size)
        assertEquals(Resource.Loading, emissions[0])
        assertEquals(Resource.Success(1), emissions[1])
        assertEquals(Resource.Error("stream closed", failure), emissions[2])
    }

    @Test
    fun emptyFlowOnlyReportsLoading() = runTest {
        val emissions = flowOf<Int>().asResource().toList()

        assertEquals(listOf<Resource<Int>>(Resource.Loading), emissions)
    }

    @Test
    fun firstLoadingIsKeptWhenThereIsNoEarlierData() = runTest {
        val emissions = flowOf<Resource<Int>>(Resource.Loading, Resource.Success(1))
            .retainLastSuccess()
            .toList()

        assertEquals(listOf(Resource.Loading, Resource.Success(1)), emissions)
    }

    @Test
    fun restartedStreamShowsTheLastDataInsteadOfLoading() = runTest {
        var collections = 0
        val retained = flow<Resource<Int>> {
            collections++
            emit(Resource.Loading)
            emit(Resource.Success(collections))
        }.retainLastSuccess()

        assertEquals(listOf(Resource.Loading, Resource.Success(1)), retained.toList())
        assertEquals(listOf<Resource<Int>>(Resource.Success(1), Resource.Success(2)), retained.toList())
    }

    @Test
    fun errorDiscardsTheRetainedDataSoTheNextLoadShowsLoading() = runTest {
        val failure = Resource.Error("offline")
        val emissions = flowOf<Resource<Int>>(Resource.Success(1), failure, Resource.Loading)
            .retainLastSuccess()
            .toList()

        assertEquals(listOf(Resource.Success(1), failure, Resource.Loading), emissions)
    }
}
