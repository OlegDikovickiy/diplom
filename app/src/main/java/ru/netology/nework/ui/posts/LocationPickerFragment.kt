package ru.netology.nework.ui.posts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import ru.netology.nework.R
import ru.netology.nework.databinding.FragmentLocationPickerBinding

class LocationPickerFragment : Fragment() {

    private var _binding: FragmentLocationPickerBinding? = null
    private val binding: FragmentLocationPickerBinding
        get() = _binding ?: error("FragmentLocationPickerBinding is null")

    private var isLocationSelected: Boolean = false
    private var latitude: Double = TEST_LATITUDE
    private var longitude: Double = TEST_LONGITUDE

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentLocationPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupToolbar()
        setupAppBarMenu()
        readArguments()
        updateLocationInfo()

        binding.mapPlaceholder.setOnClickListener {
            selectTestLocation()
        }

        binding.selectLocationButton.setOnClickListener {
            selectTestLocation()
        }

        binding.clearLocationButton.setOnClickListener {
            isLocationSelected = false
            updateLocationInfo()
        }
    }

    private fun setupToolbar() {
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.choose_location)
    }

    private fun setupAppBarMenu() {
        val menuHost: MenuHost = requireActivity()

        menuHost.addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_post_edit, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    return when (menuItem.itemId) {
                        R.id.save -> {
                            saveLocation()
                            true
                        }

                        else -> false
                    }
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED,
        )
    }

    private fun readArguments() {
        isLocationSelected = requireArguments().getBoolean(ARG_LOCATION_SELECTED, false)
        latitude = requireArguments().getDouble(ARG_LOCATION_LATITUDE, TEST_LATITUDE)
        longitude = requireArguments().getDouble(ARG_LOCATION_LONGITUDE, TEST_LONGITUDE)
    }

    private fun selectTestLocation() {
        isLocationSelected = true
        latitude = TEST_LATITUDE
        longitude = TEST_LONGITUDE
        updateLocationInfo()
    }

    private fun updateLocationInfo() {
        binding.locationStatus.text = if (isLocationSelected) {
            getString(
                R.string.location_selected_format,
                latitude,
                longitude,
            )
        } else {
            getString(R.string.location_not_selected)
        }
    }

    private fun saveLocation() {
        findNavController().previousBackStackEntry?.savedStateHandle?.apply {
            set(KEY_LOCATION_SELECTED, isLocationSelected)
            set(KEY_LOCATION_LATITUDE, latitude)
            set(KEY_LOCATION_LONGITUDE, longitude)
        }

        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val ARG_LOCATION_SELECTED = "locationSelected"
        const val ARG_LOCATION_LATITUDE = "locationLatitude"
        const val ARG_LOCATION_LONGITUDE = "locationLongitude"

        const val KEY_LOCATION_SELECTED = "selectedLocation"
        const val KEY_LOCATION_LATITUDE = "selectedLatitude"
        const val KEY_LOCATION_LONGITUDE = "selectedLongitude"

        const val TEST_LATITUDE = 55.751244
        const val TEST_LONGITUDE = 37.618423
    }
}