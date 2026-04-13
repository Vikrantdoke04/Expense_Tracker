package com.example.expensetracker.ui.add

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.expensetracker.ExpenseViewModel
import com.example.expensetracker.data.Expense
import com.example.expensetracker.databinding.FragmentAddExpenseBinding
import com.google.android.material.chip.Chip

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpenseViewModel by activityViewModels()
    private var selectedCategory = "Food"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val categories = listOf("Food", "Transport", "Shopping", "Bills", "Health", "Other")
        categories.forEach { cat ->
            val chip = Chip(requireContext())
            chip.text = cat
            chip.isCheckable = true
            chip.isChecked = cat == selectedCategory
            chip.setOnCheckedChangeListener { _, checked ->
                if (checked) selectedCategory = cat
            }
            binding.chipGroupCategory.addView(chip)
        }

        binding.btnSave.setOnClickListener {
            val amountText = binding.etAmount.text.toString().trim()
            if (amountText.isEmpty()) {
                binding.etAmount.error = "Enter an amount"
                return@setOnClickListener
            }
            val amount = amountText.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                binding.etAmount.error = "Enter a valid amount"
                return@setOnClickListener
            }

            val expense = Expense(
                amount = amount,
                category = selectedCategory,
                note = binding.etNote.text.toString().trim()
            )

            AlertDialog.Builder(requireContext())
                .setTitle("Confirm Expense")
                .setMessage("Save Rs.${String.format("%,.0f", amount)} for $selectedCategory?")
                .setPositiveButton("Yes, Save") { _, _ ->
                    viewModel.addExpense(expense)
                    binding.etAmount.text?.clear()
                    binding.etNote.text?.clear()
                    Toast.makeText(requireContext(), "Expense saved!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}