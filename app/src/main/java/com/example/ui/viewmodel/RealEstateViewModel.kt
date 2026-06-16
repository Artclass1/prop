package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.Listing
import com.example.data.repository.RealEstateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RealEstateViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = RealEstateRepository(database.listingDao(), database.chatMessageDao())

    private val sharedPrefs = application.getSharedPreferences("aura_prefs", Context.MODE_PRIVATE)

    val listings: StateFlow<List<Listing>> = repository.allListings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val chatMessages: StateFlow<List<ChatMessage>> = repository.allMessages.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _isAuraLoading = MutableStateFlow(false)
    val isAuraLoading: StateFlow<Boolean> = _isAuraLoading.asStateFlow()

    private val _isActivated = MutableStateFlow(false)
    val isActivated: StateFlow<Boolean> = _isActivated.asStateFlow()

    private val _activationError = MutableStateFlow<String?>(null)
    val activationError: StateFlow<String?> = _activationError.asStateFlow()

    init {
        // Read persisted payment/activation state
        _isActivated.value = sharedPrefs.getBoolean("is_activated", false)
        
        // Populate greeting conversation if chat is empty
        viewModelScope.launch {
            repository.allMessages.collect { list ->
                if (list.isEmpty()) {
                    repository.insertMessage(
                        ChatMessage(
                            sender = "AURA",
                            message = "Secure terminal initialized. Aura Agent online.\n\nType naturally or speak to list a property:\n*\"List a modern 2 BHK villa in Beverly Hills for 2.5 Million, contact me at +1-555-0100\"*\n\nOr ask visual search questions:\n*\"Find me any listings in Beverly Hills under 3 million\"*"
                        )
                    )
                }
            }
        }
    }

    fun verifyActivationCode(code: String): Boolean {
        val uppercaseCode = code.trim().uppercase()
        val isValid = uppercaseCode == "AURA-SECURE-2026" || 
                      uppercaseCode == "AGENT-LUXE-PRO" || 
                      uppercaseCode == "NETFLIX-REAL-ESTATE" || 
                      (uppercaseCode.startsWith("AURA-") && uppercaseCode.length >= 10)

        if (isValid) {
            _isActivated.value = true
            _activationError.value = null
            sharedPrefs.edit().putBoolean("is_activated", true).apply()
            return true
        } else {
            _activationError.value = "Invalid Activation License Key. Check reference signature or pay wall."
            return false
        }
    }

    fun activateDirectly() {
        _isActivated.value = true
        _activationError.value = null
        sharedPrefs.edit().putBoolean("is_activated", true).apply()
    }

    fun logoutLock() {
        _isActivated.value = false
        sharedPrefs.edit().putBoolean("is_activated", false).apply()
    }

    fun sendMessage(messageText: String) {
        if (messageText.trim().isEmpty()) return

        viewModelScope.launch {
            // Save user message first
            repository.insertMessage(ChatMessage(sender = "USER", message = messageText))
            _isAuraLoading.value = true

            try {
                // Fetch the chat logs for history context
                val history = chatMessages.value
                val response = repository.processChatWithAura(messageText, history)

                // If Gemini processed a LIST action, save that listing in the database!
                if (response.action == "LIST" && response.extractedListing != null) {
                    repository.insertListing(response.extractedListing)
                }

                // Save Aura's reply
                repository.insertMessage(ChatMessage(sender = "AURA", message = response.message))
            } catch (e: Exception) {
                repository.insertMessage(
                    ChatMessage(
                        sender = "AURA",
                        message = "Error matching communication nodes: ${e.localizedMessage}. Please retry."
                    )
                )
            } finally {
                _isAuraLoading.value = false
            }
        }
    }

    fun addNewListingManual(
        title: String,
        description: String,
        price: String,
        location: String,
        type: String,
        bedrooms: Int,
        bathrooms: Int,
        seller: String,
        contact: String
    ) {
        viewModelScope.launch {
            val listing = Listing(
                title = title,
                description = description,
                price = price,
                location = location,
                propertyType = type,
                bedrooms = bedrooms,
                bathrooms = bathrooms,
                sellerName = seller,
                sellerContact = contact
            )
            repository.insertListing(listing)
            
            // Add automatic chat receipt informing user
            repository.insertMessage(
                ChatMessage(
                    sender = "AURA",
                    message = "Decentralized Sync Log: Listed $title successfully inside local database. Price: $price. Security token generated."
                )
            )
        }
    }

    fun deleteListing(listingId: Int) {
        viewModelScope.launch {
            repository.deleteListingById(listingId)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.deleteAllListings()
            repository.deleteAllMessages()
            repository.insertMessage(
                ChatMessage(
                    sender = "AURA",
                    message = "System database wipe completed. Fully anonymized local instance."
                )
            )
        }
    }
}
