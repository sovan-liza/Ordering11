package com.example.ordering1.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.ordering1.R
import com.example.ordering1.Utils
import com.example.ordering1.activity.UsersMainActivity
import com.example.ordering1.databinding.FragmentOTPBinding
import com.example.ordering1.model.Users
import com.example.ordering1.viewmodels.AuthViewModel
import kotlinx.coroutines.IO_PARALLELISM_PROPERTY_NAME
import kotlinx.coroutines.launch


class OTPFragment : Fragment() {

    private val viewModel: AuthViewModel by viewModels()
    private lateinit var binding: FragmentOTPBinding
    private lateinit var userNumber: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentOTPBinding.inflate(layoutInflater)

        getUserNumber()          // ✅ Receive + show number
        customizingEnteringOTP()
        sendOTP()                // ✅ Send OTP once
        onLoginButtonClicked()
        onBackButtonClicked()

        return binding.root
    }

    // ✅ Receive + show number safely
    private fun getUserNumber() {

        userNumber = arguments?.getString("number") ?: ""

        binding.tvUserNumber.text = userNumber

        if (userNumber.isEmpty()) {
            Utils.showToast(requireContext(), "Invalid phone number")
            findNavController().popBackStack()
        }
    }

    // ✅ Send OTP using SAME number
    private fun sendOTP() {

        Utils.showDialog(requireContext(), "Sending OTP...")

        viewModel.sendOTP(userNumber, requireActivity())

        lifecycleScope.launch {
            viewModel.otpSent.collect { isSent ->

                Utils.hideDialog()

                if (isSent) {
                    Utils.showToast(requireContext(), "OTP sent successfully")
                } else {
                    Utils.showToast(requireContext(), "Failed to send OTP")
                }


            }
        }
    }

    private fun onLoginButtonClicked() {

        binding.btnLogin.setOnClickListener {

            Utils.showDialog(requireContext(), "Signing you in...")

            val editTexts = arrayOf(
                binding.etOtp1,
                binding.etOtp2,
                binding.etOtp3,
                binding.etOtp4,
                binding.etOtp5,
                binding.etOtp6
            )

            val otp = editTexts.joinToString("") { it.text.toString() }

            if (otp.length < editTexts.size) {
                Utils.hideDialog()
                Utils.showToast(requireContext(), "Please enter correct OTP")
            } else {
                editTexts.forEach { it.text?.clear();it.clearFocus() }
                verifyOtp(otp)
            }
        }
    }

    // ✅ Verify using same number
    private fun verifyOtp(otp: String) {

        val user = Users(uid = Utils.getCurrentUserId(), userPhoneNumber = userNumber, userAddress = null)
        viewModel.signInWithPhoneAuthCredential(otp, userNumber,user)
        lifecycleScope.launch {
            viewModel.isSingnedInSuccssfully.collect {


                Utils.hideDialog()
                if (it) {

                    Utils.showToast(requireContext(), "Logged in successfully")
                    startActivity(Intent(requireActivity(), UsersMainActivity::class.java))
                    requireActivity().finish()
                }
            }
        }
    }

    private fun onBackButtonClicked() {
        binding.tbOtpFragment.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    // OTP box auto focus
    private fun customizingEnteringOTP() {

        val editTexts = arrayOf(
            binding.etOtp1,
            binding.etOtp2,
            binding.etOtp3,
            binding.etOtp4,
            binding.etOtp5,
            binding.etOtp6
        )

        for (i in editTexts.indices) {

            editTexts[i].addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {

                    if (s?.length == 1 && i < editTexts.size - 1) {
                        editTexts[i + 1].requestFocus()
                    } else if (s?.isEmpty() == true && i > 0) {
                        editTexts[i - 1].requestFocus()
                    }
                }
            })
        }
    }
}


