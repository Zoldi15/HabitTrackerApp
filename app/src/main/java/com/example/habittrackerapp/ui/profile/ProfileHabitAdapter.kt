package com.example.habittrackerapp.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.habittrackerapp.databinding.ItemHabitBinding
import com.example.habittrackerapp.model.HabitResponse

class ProfileHabitAdapter : ListAdapter<HabitResponse, ProfileHabitAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class HabitViewHolder(
        private val binding: ItemHabitBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(habit: HabitResponse) {
            binding.tvHabitName.text = habit.name

            val categoryName = habit.category?.name
            if (!categoryName.isNullOrBlank()) {
                binding.tvCategory.text = categoryName
                binding.tvCategory.visibility = View.VISIBLE
            } else {
                binding.tvCategory.visibility = View.GONE
            }

            if (habit.goal.isNotBlank()) {
                binding.tvGoal.text = "Cél: ${habit.goal}"
                binding.tvGoal.visibility = View.VISIBLE
            } else {
                binding.tvGoal.visibility = View.GONE
            }

            if (!habit.description.isNullOrBlank()) {
                binding.tvDescription.text = habit.description
                binding.tvDescription.visibility = View.VISIBLE
            } else {
                binding.tvDescription.visibility = View.GONE
            }
        }
    }

    private class HabitDiffCallback : DiffUtil.ItemCallback<HabitResponse>() {
        override fun areItemsTheSame(oldItem: HabitResponse, newItem: HabitResponse): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: HabitResponse, newItem: HabitResponse): Boolean {
            return oldItem == newItem
        }
    }
}
