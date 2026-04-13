package com.example.expensetracker.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.R
import com.example.expensetracker.data.Expense
import com.example.expensetracker.databinding.ItemExpenseBinding
import java.text.SimpleDateFormat
import java.util.*

class ExpenseListAdapter : ListAdapter<Expense, ExpenseListAdapter.ExpenseViewHolder>(DIFF_CALLBACK) {

    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    inner class ExpenseViewHolder(private val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: Expense) {
            binding.tvItemNote.text =
                if (expense.note.isNotBlank()) expense.note else expense.category
            binding.tvItemCategory.text = expense.category
            binding.tvItemAmount.text = "Rs.${String.format("%,.0f", expense.amount)}"
            binding.tvItemDate.text = sdf.format(Date(expense.date))

            // Emoji icon based on category
            val icon = when (expense.category) {
                "Food"      -> "🍱"
                "Transport" -> "🚌"
                "Shopping"  -> "🛍️"
                "Bills"     -> "📄"
                "Health"    -> "💊"
                else        -> "📦"
            }
            binding.root.findViewById<TextView>(R.id.tv_item_icon).text = icon
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getExpenseAt(position: Int): Expense = getItem(position)

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Expense>() {
            override fun areItemsTheSame(old: Expense, new: Expense) = old.id == new.id
            override fun areContentsTheSame(old: Expense, new: Expense) = old == new
        }
    }
}