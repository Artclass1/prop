package com.example.data.repository

import com.example.data.local.ListingDao
import com.example.data.local.ChatMessageDao
import com.example.data.model.Listing
import com.example.data.model.ChatMessage
import com.example.data.remote.GeminiClient
import com.example.data.remote.SystemResponse
import kotlinx.coroutines.flow.Flow

class RealEstateRepository(
    private val listingDao: ListingDao,
    private val chatMessageDao: ChatMessageDao
) {
    val allListings: Flow<List<Listing>> = listingDao.getAllListings()
    val allMessages: Flow<List<ChatMessage>> = chatMessageDao.getAllMessages()

    suspend fun getAllListingsList(): List<Listing> = listingDao.getAllListingsList()

    suspend fun insertListing(listing: Listing): Long = listingDao.insertListing(listing)

    suspend fun deleteListingById(id: Int) = listingDao.deleteListingById(id)

    suspend fun deleteAllListings() = listingDao.deleteAllListings()

    suspend fun insertMessage(message: ChatMessage): Long = chatMessageDao.insertMessage(message)

    suspend fun deleteAllMessages() = chatMessageDao.deleteAllMessages()

    suspend fun processChatWithAura(
        userInput: String,
        history: List<ChatMessage>
    ): SystemResponse {
        val listings = listingDao.getAllListingsList()
        return GeminiClient.processChat(userInput, history, listings)
    }
}
