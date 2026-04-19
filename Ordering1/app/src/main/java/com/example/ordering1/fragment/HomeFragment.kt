package com.example.ordering1.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.ordering1.Constatns
import com.example.ordering1.R
import com.example.ordering1.adapters.AdapterCategory
import com.example.ordering1.databinding.FragmentHomeBinding
import com.example.ordering1.model.Category
import androidx.fragment.app.viewModels
import android.util.Log
import com.example.ordering1.viewmodels.UserViewModel

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    val viewModel : UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(layoutInflater)
        setStatusBarColor()
        setAllCategories()
        navigatingToSearchFragment()
        get()
        return binding.root
    }
    private fun get() {
        viewModel.getAll().observe(viewLifecycleOwner){
            for(i in it){
                Log.d("vvv" , i.productTitle.toString())
                Log.d("vvv" , i.productCount.toString())
            }
        }
    }

    private fun navigatingToSearchFragment() {
        binding.searchCv.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_searchFragment)
        }
    }

    private fun setAllCategories(){
        val  categoryList = ArrayList<Category>()
        for (i in 0 until  Constatns.allProductsCategoryIcon.size){
            categoryList.add(
                Category(
                    Constatns.allProductsCatagory[i],
                    Constatns.allProductsCategoryIcon[i]
                )
            )
        }
        binding.rvCategories.adapter= AdapterCategory(categoryList,::onCategoryIconClicked)
    }
    fun onCategoryIconClicked(category: Category){
        val bundle = Bundle()
        bundle.putString("category",category.title)
        findNavController().navigate(R.id.action_homeFragment_to_categoryFragment,bundle)
    }
    private fun setStatusBarColor(){
        activity?.window?.apply {
            val statusBarColors= ContextCompat.getColor(requireContext(), R.color.dar_yellow)
            statusBarColor = statusBarColors
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
                decorView.systemUiVisibility= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }


}