package ru.netology.nework.ui.users

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.R
import ru.netology.nework.databinding.ItemJobBinding
import ru.netology.nework.model.Job
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JobsAdapter(
    private var jobs: List<Job>,
    private val onEditClick: ((Job) -> Unit)? = null,
    private val onRemoveClick: ((Job) -> Unit)? = null,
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

        return JobViewHolder(
            binding = binding,
            onEditClick = onEditClick,
            onRemoveClick = onRemoveClick,
        )
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        holder.bind(jobs[position])
    }

    override fun getItemCount(): Int = jobs.size

    class JobViewHolder(
        private val binding: ItemJobBinding,
        private val onEditClick: ((Job) -> Unit)?,
        private val onRemoveClick: ((Job) -> Unit)?,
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
            binding.link.visibility = if (job.link.isNullOrBlank()) {
                View.GONE
            } else {
                View.VISIBLE
            }

            val hasActions = onEditClick != null || onRemoveClick != null
            binding.menu.visibility = if (hasActions) View.VISIBLE else View.GONE

            binding.menu.setOnClickListener {
                PopupMenu(context, binding.menu).apply {
                    menu.add(R.string.edit)
                    menu.add(R.string.remove)

                    setOnMenuItemClickListener { item ->
                        when (item.title) {
                            context.getString(R.string.edit) -> {
                                onEditClick?.invoke(job)
                                true
                            }

                            context.getString(R.string.remove) -> {
                                onRemoveClick?.invoke(job)
                                true
                            }

                            else -> false
                        }
                    }
                }.show()
            }
        }

        private fun formatDate(timestamp: Long): String {
            return SimpleDateFormat("dd MMM yyyy", Locale("ru"))
                .format(Date(timestamp))
        }
    }
}