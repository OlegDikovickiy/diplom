package ru.netology.nework.ui.users

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.R
import ru.netology.nework.databinding.ItemJobBinding
import ru.netology.nework.model.Job
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JobsAdapter(
    private var jobs: List<Job>,
) : RecyclerView.Adapter<JobsAdapter.JobViewHolder>() {

    fun submitList(newJobs: List<Job>) {
        jobs = newJobs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val binding = ItemJobBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )

        return JobViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        holder.bind(jobs[position])
    }

    override fun getItemCount(): Int = jobs.size

    class JobViewHolder(
        private val binding: ItemJobBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(job: Job) {
            val context = binding.root.context

            binding.company.text = job.company
            binding.position.text = job.position

            binding.period.text = if (job.finish == null) {
                context.getString(
                    R.string.job_period_current_format,
                    formatDate(job.start),
                )
            } else {
                context.getString(
                    R.string.job_period_format,
                    formatDate(job.start),
                    formatDate(job.finish),
                )
            }

            binding.link.text = job.link.orEmpty()
        }

        private fun formatDate(timestamp: Long): String {
            return SimpleDateFormat("dd MMM yyyy", Locale("ru"))
                .format(Date(timestamp))
        }
    }
}