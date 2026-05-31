package ru.netology.nework.ui.events

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nework.R
import ru.netology.nework.databinding.ItemEventBinding
import ru.netology.nework.model.AttachmentType
import ru.netology.nework.model.Event
import ru.netology.nework.model.EventType
import ru.netology.nework.util.DateTimeFormatter
import ru.netology.nework.util.ExternalMediaOpener
import ru.netology.nework.util.SimpleImageLoader

class EventsAdapter(
    private var events: List<Event>,
    private var isAuthenticated: Boolean,
    private val onEventClick: (Event) -> Unit,
    private val onLikeClick: (Event) -> Unit,
    private val onEditClick: (Event) -> Unit,
    private val onRemoveClick: (Event) -> Unit,
) : RecyclerView.Adapter<EventsAdapter.EventViewHolder>() {

    fun submitList(newEvents: List<Event>) {
        events = newEvents
        notifyDataSetChanged()
    }

    fun setAuthenticated(value: Boolean) {
        isAuthenticated = value
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )

        return EventViewHolder(
            binding = binding,
            isAuthenticatedProvider = { isAuthenticated },
            onEventClick = onEventClick,
            onLikeClick = onLikeClick,
            onEditClick = onEditClick,
            onRemoveClick = onRemoveClick,
        )
    }

    override fun getItemCount(): Int = events.size

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(events[position])
    }

    class EventViewHolder(
        private val binding: ItemEventBinding,
        private val isAuthenticatedProvider: () -> Boolean,
        private val onEventClick: (Event) -> Unit,
        private val onLikeClick: (Event) -> Unit,
        private val onEditClick: (Event) -> Unit,
        private val onRemoveClick: (Event) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(event: Event) {
            binding.avatar.text = event.author.firstOrNull()?.uppercase() ?: "?"
            binding.author.text = event.author
            binding.published.text = DateTimeFormatter.format(event.published)

            binding.eventDate.text = itemView.context.getString(
                R.string.event_datetime_format,
                DateTimeFormatter.format(event.datetime),
            )

            binding.eventType.text = when (event.type) {
                EventType.ONLINE -> itemView.context.getString(R.string.event_type_online)
                EventType.OFFLINE -> itemView.context.getString(R.string.event_type_offline)
            }

            binding.content.text = event.content

            binding.likeIcon.setImageResource(
                if (event.likedByMe) R.drawable.ic_like_filled else R.drawable.ic_like,
            )
            binding.likeCount.text = event.likes.toString()

            binding.attachmentImage.isVisible = event.attachment?.type == AttachmentType.IMAGE
            binding.attachmentContainer.isVisible =
                event.attachment?.type == AttachmentType.AUDIO ||
                        event.attachment?.type == AttachmentType.VIDEO

            when (event.attachment?.type) {
                AttachmentType.IMAGE -> {
                    SimpleImageLoader.load(
                        imageView = binding.attachmentImage,
                        url = event.attachment.url,
                    )

                    binding.attachmentImage.setOnClickListener {
                        ExternalMediaOpener.open(itemView.context, event.attachment)
                    }
                }

                AttachmentType.VIDEO -> {
                    binding.attachmentIcon.setImageResource(R.drawable.ic_video)
                    binding.attachment.text = itemView.context.getString(R.string.attachment_video)
                }

                AttachmentType.AUDIO -> {
                    binding.attachmentIcon.setImageResource(R.drawable.ic_audio)
                    binding.attachment.text = itemView.context.getString(R.string.attachment_audio)
                }

                null -> Unit
            }

            binding.attachmentContainer.setOnClickListener {
                ExternalMediaOpener.open(itemView.context, event.attachment)
            }

            binding.linkContainer.isVisible = event.link != null
            binding.link.text = event.link.orEmpty()
            binding.linkContainer.setOnClickListener {
                val url = event.link ?: return@setOnClickListener
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                itemView.context.startActivity(intent)
            }

            binding.menu.isVisible = event.ownedByMe && isAuthenticatedProvider()
            binding.menu.setOnClickListener {
                PopupMenu(itemView.context, binding.menu).apply {
                    inflate(R.menu.menu_card_owner)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.edit -> {
                                onEditClick(event)
                                true
                            }

                            R.id.remove -> {
                                onRemoveClick(event)
                                true
                            }

                            else -> false
                        }
                    }
                }.show()
            }

            binding.likeButton.setOnClickListener {
                onLikeClick(event)
            }

            binding.shareButton.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, event.content)
                }

                itemView.context.startActivity(
                    Intent.createChooser(
                        intent,
                        itemView.context.getString(R.string.share),
                    ),
                )
            }

            binding.card.setOnClickListener {
                onEventClick(event)
            }
        }
    }
}