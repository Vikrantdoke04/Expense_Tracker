package com.example.expensetracker.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.expensetracker.ExpenseViewModel
import com.example.expensetracker.R
import com.example.expensetracker.data.Expense
import com.example.expensetracker.databinding.FragmentDashboardBinding
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpenseViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnPrevMonth.setOnClickListener { viewModel.goToPreviousMonth() }
        binding.btnNextMonth.setOnClickListener { viewModel.goToNextMonth() }

        viewModel.currentMonth.observe(viewLifecycleOwner) { updateDashboard() }
        viewModel.expenses.observe(viewLifecycleOwner) { updateDashboard() }
    }

    private fun updateDashboard() {
        val cal = viewModel.currentMonth.value!!
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        binding.tvMonthYear.text = sdf.format(cal.time)

        val expenses = viewModel.getMonthExpenses()
        val total = expenses.sumOf { it.amount }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        binding.tvTotalAmount.text = "Rs.${String.format("%,.0f", total)}"
        binding.tvTransactionCount.text = "${expenses.size} transactions"
        binding.tvDailyAvg.text = "Rs.${String.format("%,.0f", total / daysInMonth)}/day"

        val catMap = mapOf(
            "Food"      to expenses.filter { it.category == "Food" }.sumOf { it.amount },
            "Transport" to expenses.filter { it.category == "Transport" }.sumOf { it.amount },
            "Shopping"  to expenses.filter { it.category == "Shopping" }.sumOf { it.amount },
            "Bills"     to expenses.filter { it.category == "Bills" }.sumOf { it.amount },
            "Health"    to expenses.filter { it.category == "Health" }.sumOf { it.amount },
            "Other"     to expenses.filter { it.category == "Other" }.sumOf { it.amount }
        )

        val topCat = catMap.maxByOrNull { it.value }
        binding.tvTopCategory.text = if ((topCat?.value ?: 0.0) > 0) topCat?.key ?: "-" else "-"

        updateBar(binding.barFood, binding.tvAmtFood, catMap["Food"] ?: 0.0, total)
        updateBar(binding.barTransport, binding.tvAmtTransport, catMap["Transport"] ?: 0.0, total)
        updateBar(binding.barShopping, binding.tvAmtShopping, catMap["Shopping"] ?: 0.0, total)
        updateBar(binding.barBills, binding.tvAmtBills, catMap["Bills"] ?: 0.0, total)
        updateBar(binding.barHealth, binding.tvAmtHealth, catMap["Health"] ?: 0.0, total)
        updateBar(binding.barOther, binding.tvAmtOther, catMap["Other"] ?: 0.0, total)

        if (expenses.isEmpty()) {
            binding.tvNoData.visibility = View.VISIBLE
            binding.layoutRecent.visibility = View.GONE
        } else {
            binding.tvNoData.visibility = View.GONE
            binding.layoutRecent.visibility = View.VISIBLE
            showRecentExpenses(expenses.take(5))
        }
    }

    private fun updateBar(bar: View, tvAmt: TextView, amount: Double, total: Double) {
        tvAmt.text = "Rs.${String.format("%,.0f", amount)}"
        val params = bar.layoutParams as LinearLayout.LayoutParams
        params.weight = if (total > 0) (amount / total).toFloat() else 0f
        bar.layoutParams = params
    }

    private fun showRecentExpenses(expenses: List<Expense>) {
        binding.layoutRecent.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        expenses.forEach { expense ->
            val row = inflater.inflate(R.layout.item_expense, binding.layoutRecent, false)
            row.findViewById<TextView>(R.id.tv_item_note).text =
                if (expense.note.isNotBlank()) expense.note else expense.category
            row.findViewById<TextView>(R.id.tv_item_category).text = expense.category
            row.findViewById<TextView>(R.id.tv_item_amount).text =
                "Rs.${String.format("%,.0f", expense.amount)}"
            row.findViewById<TextView>(R.id.tv_item_date).text =
                sdf.format(Date(expense.date))
            binding.layoutRecent.addView(row)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}