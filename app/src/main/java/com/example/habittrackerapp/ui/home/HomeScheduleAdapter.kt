package com.example.habittrackerapp.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.habittrackerapp.databinding.ItemHomeScheduleBinding
import com.example.habittrackerapp.model.ScheduleResponse
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class HomeScheduleAdapter(
    private val onItemClick: ((ScheduleResponse) -> Unit)? = null,
    private val onCompleteClick: ((ScheduleResponse) -> Unit)? = null
) : ListAdapter<ScheduleResponse, HomeScheduleAdapter.ScheduleViewHolder>(
    ScheduleDiffCallback()
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ScheduleViewHolder {
        val binding = ItemHomeScheduleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ScheduleViewHolder(binding, onItemClick, onCompleteClick)
    }

    override fun onBindViewHolder(
        holder: ScheduleViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    class ScheduleViewHolder(
        private val binding: ItemHomeScheduleBinding,
        private val onItemClick: ((ScheduleResponse) -> Unit)? = null,
        private val onCompleteClick: ((ScheduleResponse) -> Unit)? = null
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(schedule: ScheduleResponse) {
            binding.root.setOnClickListener {
                onItemClick?.invoke(schedule)
            }
            binding.btnCompleteSchedule.setOnClickListener {
                onCompleteClick?.invoke(schedule)
            }

            binding.tvHabitName.text =
                schedule.habit?.name ?: "Ismeretlen szokás"

            binding.tvCategory.text =
                schedule.habit?.category?.name ?: "Nincs kategória"

            binding.tvDescription.text =
                schedule.habit?.description
                    ?.takeIf { it.isNotBlank() }
                    ?: "Nincs leírás"

            binding.tvTime.text =
                "${formatTime(schedule.startTime)} – ${formatTime(schedule.endTime)}"

            binding.tvNotes.text = schedule.notes.orEmpty()
            binding.tvNotes.visibility =
                if (schedule.notes.isNullOrBlank()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }

            val isCompleted = schedule.status.equals("Completed", ignoreCase = true) ||
                    schedule.progress.any { it.progressValue >= 1.0 }

            if (isCompleted) {
                binding.tvCompletedStatus.visibility = View.VISIBLE
                binding.tvCompletedStatus.text = "Befejezve"
                binding.btnCompleteSchedule.visibility = View.GONE
            } else {
                binding.tvCompletedStatus.visibility = View.GONE
                binding.btnCompleteSchedule.visibility = View.VISIBLE
            }
        }

        private fun formatTime(value: String?): String {
            if (value.isNullOrBlank()) return "--:--"

            val patterns = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSSX",
                "yyyy-MM-dd'T'HH:mm:ssX",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd HH:mm:ss"
            )

            for (pattern in patterns) {
                try {
                    val parser = SimpleDateFormat(pattern, Locale.US)
                    parser.timeZone = TimeZone.getTimeZone("UTC")

                    val date = parser.parse(value) ?: continue

                    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
                    formatter.timeZone = TimeZone.getDefault()

                    return formatter.format(date)
                } catch (_: Exception) {
                    // Következő dátumformátum kipróbálása.
                    continue
                }
            }

            // Ha a szerver csak időpontot küld, például 09:30:00.
            val timePart = value.substringAfterLast('T')
                .substringBefore('.')
                .substringBefore('+')

            return if (timePart.matches(Regex("\\d{2}:\\d{2}(:\\d{2})?"))) {
                timePart.take(5)
            } else {
                value
            }
        }
    }

    class ScheduleDiffCallback : DiffUtil.ItemCallback<ScheduleResponse>() {

        override fun areItemsTheSame(
            oldItem: ScheduleResponse,
            newItem: ScheduleResponse
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: ScheduleResponse,
            newItem: ScheduleResponse
        ): Boolean {
            return oldItem == newItem
        }
    }
}
