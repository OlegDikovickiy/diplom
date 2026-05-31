package ru.netology.nework.ui.location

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
import ru.netology.nework.util.SimpleImageLoader
import ru.netology.nework.util.StaticMapTileUrlResolver

class LocationPickerFragment : Fragment() {

    private var _binding: FragmentLocationPickerBinding? = null
    private val binding: FragmentLocationPickerBinding
        get() = _binding ?: error("FragmentLocationPickerBinding is null")

    private var selected = false
    private var latitude = TEST_LATITUDE
    private var longitude = TEST_LONGITUDE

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
        setupClickListeners()
        renderLocation()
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
        selected = arguments?.getBoolean(ARG_LOCATION_SELECTED, false) ?: false
        latitude = arguments?.getDouble(ARG_LOCATION_LATITUDE, TEST_LATITUDE) ?: TEST_LATITUDE
        longitude = arguments?.getDouble(ARG_LOCATION_LONGITUDE, TEST_LONGITUDE) ?: TEST_LONGITUDE
    }

    private fun setupClickListeners() {
        binding.mapPlaceholder.setOnClickListener {
            selected = true
            renderLocation()
        }

        binding.selectLocationButton.setOnClickListener {
            selected = true
            latitude = TEST_LATITUDE
            longitude = TEST_LONGITUDE
            renderLocation()
        }

        binding.clearLocationButton.setOnClickListener {
            selected = false
            renderLocation()
        }
    }

    private fun renderLocation() {
        SimpleImageLoader.load(
            imageView = binding.mapImage,
            url = StaticMapTileUrlResolver.resolve(
                latitude = latitude,
                longitude = longitude,
            ),
        )

        binding.locationStatus.text = if (selected) {
            getString(
                R.string.location_selected_format,
                latitude,
                longitude,
            )
        } else {
            getString(R.string.location_not_selected)
        }

        binding.locationIcon.alpha = if (selected) {
            SELECTED_MARKER_ALPHA
        } else {
            NOT_SELECTED_MARKER_ALPHA
        }
    }

    private fun saveLocation() {
        findNavController().previousBackStackEntry?.savedStateHandle?.set(
            KEY_LOCATION_SELECTED,
            selected,
        )

        if (selected) {
            findNavController().previousBackStackEntry?.savedStateHandle?.set(
                KEY_LOCATION_LATITUDE,
                latitude,
            )

            findNavController().previousBackStackEntry?.savedStateHandle?.set(
                KEY_LOCATION_LONGITUDE,
                longitude,
            )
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

        const val SELECTED_MARKER_ALPHA = 1.0f
        const val NOT_SELECTED_MARKER_ALPHA = 0.45f
    }
}