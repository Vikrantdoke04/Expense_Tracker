package com.example.expensetracker.ui.dashboard

import android.graphics.Color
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
import com.example.expensetracker.databinding.FragmentDashboardBinding
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpenseViewModel by activityViewModels()

    private var currentYear = Calendar.getInstance().get(Calendar.YEAR)
    private var currentMonth = Calendar.getInstance().get(Calendar.MONTH)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateMonthDisplay()

        binding.btnPrevMonth.setOnClickListener {
            if (currentMonth == 0) {
                currentMonth = 11
                currentYear--
            } else {
                currentMonth--
            }
            updateMonthDisplay()
            updateDashboard()
        }

        binding.btnNextMonth.setOnClickListener {
            if (currentMonth == 11) {
                currentMonth = 0
                currentYear++
            } else {
                currentMonth++
            }
            updateMonthDisplay()
            updateDashboard()
        }

        viewModel.expenses.observe(viewLifecycleOwner) {
            updateDashboard()
        }
    }

    private fun updateMonthDisplay() {
        val cal = Calendar.getInstance()
        cal.set(currentYear, currentMonth, 1)
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        binding.tvMonthYear.text = sdf.format(cal.time)
    }

    private fun updateDashboard() {
        val allExpenses = viewModel.expenses.value ?: emptyList()

        val monthExpenses = allExpenses.filter {
            val cal = Calendar.getInstance()
            cal.timeInMillis = it.date
            cal.get(Calendar.MONTH) == currentMonth &&
                    cal.get(Calendar.YEAR) == currentYear
        }

        val total = monthExpenses.sumOf { it.amount }
        binding.tvTotalAmount.text = "Rs.${String.format("%,.0f", total)}"
        binding.tvTransactionCount.text = monthExpenses.size.toString()

        val days = Calendar.getInstance().let {
            if (currentMonth == it.get(Calendar.MONTH) && currentYear == it.get(Calendar.YEAR))
                it.get(Calendar.DAY_OF_MONTH)
            else
                it.apply { set(currentYear, currentMonth, 1) }
                    .getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        val dailyAvg = if (days > 0) total / days else 0.0
        binding.tvDailyAvg.text = "Rs.${String.format("%,.0f", dailyAvg)}"

        val categoryTotals = mapOf(
            "Food" to monthExpenses.filter { it.category == "Food" }.sumOf { it.amount },
            "Transport" to monthExpenses.filter { it.category == "Transport" }.sumOf { it.amount },
            "Shopping" to monthExpenses.filter { it.category == "Shopping" }.sumOf { it.amount },
            "Bills" to monthExpenses.filter { it.category == "Bills" }.sumOf { it.amount },
            "Health" to monthExpenses.filter { it.category == "Health" }.sumOf { it.amount },
            "Other" to monthExpenses.filter { it.category == "Other" }.sumOf { it.amount }
        )

        val topCategory = categoryTotals.maxByOrNull { it.value }?.key ?: "-"
        binding.tvTopCategory.text = topCategory

        // Update bars
        val maxVal = categoryTotals.values.maxOrNull() ?: 1.0
        updateBar(binding.barFood, binding.tvAmtFood, categoryTotals["Food"] ?: 0.0, maxVal)
        updateBar(binding.barTransport, binding.tvAmtTransport, categoryTotals["Transport"] ?: 0.0, maxVal)
        updateBar(binding.barShopping, binding.tvAmtShopping, categoryTotals["Shopping"] ?: 0.0, maxVal)
        updateBar(binding.barBills, binding.tvAmtBills, categoryTotals["Bills"] ?: 0.0, maxVal)
        updateBar(binding.barHealth, binding.tvAmtHealth, categoryTotals["Health"] ?: 0.0, maxVal)
        updateBar(binding.barOther, binding.tvAmtOther, categoryTotals["Other"] ?: 0.0, maxVal)

        // Update pie chart
        updatePieChart(categoryTotals)

        // Recent expenses
        val recent = monthExpenses.sortedByDescending { it.date }.take(5)
        if (recent.isEmpty()) {
            binding.tvNoData.visibility = View.VISIBLE
            binding.layoutRecent.visibility = View.GONE
        } else {
            binding.tvNoData.visibility = View.GONE
            binding.layoutRecent.visibility = View.VISIBLE
            binding.layoutRecent.removeAllViews()

            val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
            recent.forEach { expense ->
                val itemView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_expense, binding.layoutRecent, false)
                itemView.findViewById<TextView>(R.id.tv_item_note).text =
                    if (expense.note.isNotBlank()) expense.note else expense.category
                itemView.findViewById<TextView>(R.id.tv_item_category).text = expense.category
                itemView.findViewById<TextView>(R.id.tv_item_amount).text =
                    "Rs.${String.format("%,.0f", expense.amount)}"
                itemView.findViewById<TextView>(R.id.tv_item_date).text =
                    sdf.format(Date(expense.date))
                val icon = when (expense.category) {
                    "Food" -> "🍱"
                    "Transport" -> "🚌"
                    "Shopping" -> "🛍️"
                    "Bills" -> "📄"
                    "Health" -> "💊"
                    else -> "📦"
                }
                itemView.findViewById<TextView>(R.id.tv_item_icon).text = icon
                binding.layoutRecent.addView(itemView)
            }
        }
    }

    private fun updateBar(barView: View, amountView: TextView, amount: Double, maxVal: Double) {
        val weight = if (maxVal > 0) (amount / maxVal).toFloat() else 0f
        val params = barView.layoutParams as LinearLayout.LayoutParams
        params.weight = weight
        barView.layoutParams = params
        amountView.text = "Rs.${String.format("%,.0f", amount)}"
    }

    private fun updatePieChart(categoryTotals: Map<String, Double>) {
        val entries = ArrayList<PieEntry>()
        val colors = ArrayList<Int>()

        val categoryColors = mapOf(
            "Food" to Color.parseColor("#FF6B6B"),
            "Transport" to Color.parseColor("#4ECDC4"),
            "Shopping" to Color.parseColor("#45B7D1"),
            "Bills" to Color.parseColor("#FFA07A"),
            "Health" to Color.parseColor("#98D8C8"),
            "Other" to Color.parseColor("#C3A6FF")
        )

        categoryTotals.forEach { (category, amount) ->
            if (amount > 0) {
                entries.add(PieEntry(amount.toFloat(), category))
                colors.add(categoryColors[category] ?: Color.GRAY)
            }
        }

        if (entries.isEmpty()) {
            binding.pieChart.visibility = View.GONE
            return
        }

        binding.pieChart.visibility = View.VISIBLE

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = Color.WHITE

        val data = PieData(dataSet)
        data.setValueFormatter(PercentFormatter(binding.pieChart))

        binding.pieChart.apply {
            this.data = data
            setUsePercentValues(true)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 40f
            setHoleColor(Color.WHITE)
            legend.isEnabled = true
            legend.textSize = 12f
            setEntryLabelColor(Color.BLACK)
            setEntryLabelTextSize(11f)
            animateY(800)
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}