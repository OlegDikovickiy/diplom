package ru.netology.nework.ui.users

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ru.netology.nework.R
import ru.netology.nework.data.api.NetworkProvider
import ru.netology.nework.databinding.FragmentJobEditBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class JobEditFragment : Fragment() {

    private var _binding: FragmentJobEditBinding? = null
    private val binding: FragmentJobEditBinding
        get() = _binding ?: error("FragmentJobEditBinding is null")

    private var jobId: Long = NEW_JOB_ID
    private var startDate: Long = System.currentTimeMillis()
    private var finishDate: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentJobEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        jobId = requireArguments().getLong(ARG_JOB_ID, NEW_JOB_ID)

        setupToolbar()
        setupAppBarMenu()
        setupInitialData()
        setupClickListeners()
    }

    private fun setupToolbar() {
        val title = if (jobId == NEW_JOB_ID) {
            getString(R.string.add_job)
        } else {
            getString(R.string.edit_job)
        }

        (requireActivity() as AppCompatActivity).supportActionBar?.title = title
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
                            saveJob()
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

    private fun setupInitialData() {
        if (jobId == NEW_JOB_ID) {
            binding.currentJob.isChecked = true
            updateDateInfo()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.jobsRepository.getMyJobById(jobId)
                    ?: error("Job not found")
            }.onSuccess { job ->
                binding.company.setText(job.company)
                binding.position.setText(job.position)
                binding.link.setText(job.link.orEmpty())

                startDate = job.start
                finishDate = job.finish

                binding.currentJob.isChecked = finishDate == null

                updateDateInfo()
            }.onFailure { error ->
                Log.e("JobEditFragment", "Job loading error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.job_loading_error,
                    Toast.LENGTH_SHORT,
                ).show()

                findNavController().navigateUp()
            }
        }
    }

    private fun setupClickListeners() {
        binding.company.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) binding.companyLayout.error = null
        }

        binding.position.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) binding.positionLayout.error = null
        }

        binding.startDateButton.setOnClickListener {
            showDatePicker(startDate) { selectedDate ->
                startDate = selectedDate
                updateDateInfo()
            }
        }

        binding.finishDateButton.setOnClickListener {
            showDatePicker(finishDate ?: System.currentTimeMillis()) { selectedDate ->
                finishDate = selectedDate
                binding.currentJob.isChecked = false
                updateDateInfo()
            }
        }

        binding.currentJob.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                finishDate = null
                updateDateInfo()
            }
        }
    }

    private fun showDatePicker(
        initialDate: Long,
        onDateSelected: (Long) -> Unit,
    ) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = initialDate
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)

                onDateSelected(calendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    private fun updateDateInfo() {
        binding.startDateInfo.text = getString(
            R.string.start_date_format,
            formatDate(startDate),
        )

        binding.finishDateInfo.text = if (finishDate == null) {
            getString(R.string.finish_date_current)
        } else {
            getString(
                R.string.finish_date_format,
                formatDate(finishDate ?: 0L),
            )
        }
    }

    private fun saveJob() {
        val company = binding.company.text?.toString()?.trim().orEmpty()
        val position = binding.position.text?.toString()?.trim().orEmpty()
        val link = binding.link.text?.toString()?.trim()?.takeIf { it.isNotBlank() }

        var isValid = true

        if (company.isBlank()) {
            binding.companyLayout.error = getString(R.string.company_empty_error)
            isValid = false
        } else {
            binding.companyLayout.error = null
        }

        if (position.isBlank()) {
            binding.positionLayout.error = getString(R.string.position_empty_error)
            isValid = false
        } else {
            binding.positionLayout.error = null
        }

        if (!isValid) {
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                NetworkProvider.jobsRepository.saveJob(
                    id = jobId,
                    company = company,
                    position = position,
                    start = startDate,
                    finish = finishDate,
                    link = link,
                )
            }.onSuccess {
                Toast.makeText(
                    requireContext(),
                    if (jobId == NEW_JOB_ID) {
                        R.string.job_created
                    } else {
                        R.string.job_saved
                    },
                    Toast.LENGTH_SHORT,
                ).show()

                findNavController().navigateUp()
            }.onFailure { error ->
                Log.e("JobEditFragment", "Job save error", error)

                Toast.makeText(
                    requireContext(),
                    R.string.job_save_error,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun formatDate(timestamp: Long): String {
        return SimpleDateFormat("dd MMM yyyy", Locale("ru"))
            .format(Date(timestamp))
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val ARG_JOB_ID = "jobId"
        const val NEW_JOB_ID = 0L
    }
}