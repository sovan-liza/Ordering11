package com.example.ordering1.viewmodels

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.example.ordering1.Utils
import com.example.ordering1.model.Users
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.TimeUnit



class AuthViewModel: ViewModel() {
    private val _verificationId= MutableStateFlow<String?>(null)
    private val _otpSent=MutableStateFlow(false)
    val otpSent = _otpSent

    private val _isSingnedInSuccssfully = MutableStateFlow(false)
    val isSingnedInSuccssfully = _isSingnedInSuccssfully

    private val _isACurrentUser= MutableStateFlow(false)
    val isACurrentUser=_isACurrentUser

    init {
        Utils.getAuthInstance().currentUser?.let {
            _isACurrentUser.value=true
        }
    }
    fun sendOTP(userNumber: String,activity: Activity){
       val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {

            }

            override fun onVerificationFailed(e: FirebaseException) {
                _otpSent.value = false
                Utils.showToast(activity, "OTP Failed: ${e.localizedMessage}")
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                _verificationId.value=verificationId
                _otpSent.value=true

            }
       }
        val options = PhoneAuthOptions.newBuilder(Utils.getAuthInstance())
            .setPhoneNumber(userNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)

    }
    fun signInWithPhoneAuthCredential(otp: String, userNumber: String, user: Users) {

        val verificationId = _verificationId.value ?: return

        val credential = PhoneAuthProvider.getCredential(verificationId, otp)

        Utils.getAuthInstance()
            .signInWithCredential(credential)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val firebaseUser = Utils.getAuthInstance().currentUser
                    var uid = firebaseUser?.uid ?: return@addOnCompleteListener

                    user.uid = uid   // assign uid to user object

                    FirebaseDatabase.getInstance()
                        .getReference("AllUsers")
                        .child("Users")
                        .child(uid)
                        .setValue(user)

                    _isSingnedInSuccssfully.value = true

                } else {
                    _isSingnedInSuccssfully.value = false
                }
            }
    }


}