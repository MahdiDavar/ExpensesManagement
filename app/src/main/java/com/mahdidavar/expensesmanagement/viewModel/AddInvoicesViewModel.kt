package com.mahdidavar.expensesmanagement.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import com.mahdidavar.expensesmanagement.feature.invoice.domain.usecase.SaveInvoiceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddInvoicesViewModel @Inject constructor(
    private val invoiceRepository: InvoiceRepository,
    private val saveInvoiceUseCase: SaveInvoiceUseCase
) : ViewModel() {
    var price by mutableStateOf("")
        private set

    var desc by mutableStateOf("")
        private set

    var category by mutableStateOf("")
        private set

    var subCategory by mutableStateOf("")
        private set

    var dateFarsi by mutableStateOf(invoiceRepository.currentDate())
        private set

    var dateNum by mutableIntStateOf(invoiceRepository.currentDateNum())
        private set

    var time by mutableStateOf("")
        private set

    var errorMessage by mutableStateOf("")
        private set

    var isSaving by mutableStateOf(false)
        private set

    private val _success = Channel<Unit>(Channel.BUFFERED)
    val success = _success.receiveAsFlow()

    private var editingInvoice: InvoicesEntity? = null

    var isEditMode by mutableStateOf(false)
        private set

    var isLoadingInvoice by mutableStateOf(false)
        private set

    fun onPriceChange(value: String) {
        price = value
            .mapNotNull { char ->
                when (char) {
                    in '0'..'9' -> char

                    in '\u06F0'..'\u06F9' ->
                        ('0'.code + char.code - '\u06F0'.code).toChar()

                    in '\u0660'..'\u0669' ->
                        ('0'.code + char.code - '\u0660'.code).toChar()

                    else -> null
                }
            }
            .take(12)
            .joinToString("")

        errorMessage = ""
    }

    fun onDescChange(value: String) {
        desc = value.take(200)
    }

    fun onCategorySelected(cat: String, sub: String) {
        category = cat
        subCategory = sub
        errorMessage = ""
    }

    fun onSubCategorySelected(sub: String) {
        subCategory = sub
        errorMessage = ""
    }

    fun onDateChange(newDate: String, newDateNum: Int) {
        dateFarsi = newDate
        dateNum = newDateNum
    }

    fun onTimeChange(newTime: String) {
        time = newTime
    }

    fun onSubCategoryRequested() {
        if (category.isBlank()) {
            errorMessage = "لطفاً ابتدا دسته‌بندی را انتخاب کنید"
        }
    }

    fun submit() {
        // جلوگیری از عملیات هم‌زمان
        if (isSaving || isLoadingInvoice) return

        // بررسی خالی نبودن مبلغ
        if (price.isBlank()) {
            errorMessage = "لطفاً مبلغ هزینه را وارد کنید"
            return
        }

        // تبدیل مبلغ به Long
        val finalPrice = price.toLongOrNull()

        // بررسی معتبر بودن مبلغ
        if (finalPrice == null || finalPrice <= 0L) {
            errorMessage = "مبلغ واردشده معتبر نیست"
            return
        }

        // بررسی انتخاب دسته‌بندی
        if (category.isBlank()) {
            errorMessage = "لطفاً دسته‌بندی را انتخاب کنید"
            return
        }

        // بررسی انتخاب زیر دسته‌بندی
        if (subCategory.isBlank()) {
            errorMessage = "لطفاً زیر‌دسته‌بندی را انتخاب کنید"
            return
        }

        errorMessage = ""
        isSaving = true

        viewModelScope.launch {
            try {
                val currentInvoice = editingInvoice

                val invoiceToSave = currentInvoice?.copy(
                    price = finalPrice,
                    category = category,
                    subCategory = subCategory,
                    des = desc,
                    time = time,
                    persianDate = dateFarsi,
                    date = dateNum
                ) ?: InvoicesEntity(
                    price = finalPrice,
                    category = category,
                    subCategory = subCategory,
                    des = desc,
                    time = time,
                    persianDate = dateFarsi,
                    date = dateNum
                )

                val isSuccessful = if (currentInvoice == null) {
                    saveInvoiceUseCase(invoiceToSave)
                } else {
                    invoiceRepository.updateInvoice(invoiceToSave)
                }

                if (isSuccessful) {
                    if (currentInvoice == null) {
                        clearForm()
                    }
                    _success.send(Unit)
                } else {
                    errorMessage = if (currentInvoice == null) {
                        "ثبت هزینه انجام نشد. لطفاً دوباره تلاش کنید."
                    } else {
                        "ویرایش هزینه انجام نشد. لطفاً دوباره تلاش کنید."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = if (isEditMode) {
                    "ویرایش هزینه با خطا مواجه شد."
                } else {
                    "ثبت هزینه با خطا مواجه شد."
                }
            } finally {
                isSaving = false
            }
        }
    }

    private fun clearForm() {
        price = ""
        category = ""
        subCategory = ""
        desc = ""
        time = ""

        dateFarsi = invoiceRepository.currentDate()
        dateNum = invoiceRepository.currentDateNum()

        errorMessage = ""

        editingInvoice = null
        isEditMode = false
    }

    fun loadInvoiceForEdit(invoiceId: Int) {
        if (isLoadingInvoice) return

        if (editingInvoice?.id == invoiceId) return

        isLoadingInvoice = true
        errorMessage = ""

        viewModelScope.launch {
            try {
                val invoice = invoiceRepository.getInvoiceById(invoiceId)
                if (invoice == null) {
                    errorMessage = "فاکتور موردنظر پیدا نشد"
                    return@launch
                }
                editingInvoice = invoice
                isEditMode = true

                price = invoice.price.toString()
                category = invoice.category
                subCategory = invoice.subCategory
                desc = invoice.des.orEmpty()
                time = invoice.time
                dateFarsi = invoice.persianDate
                dateNum = invoice.date
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage =
                    "دریافت اطلاعات فاکتور با خطا مواجه شد"
            } finally {
                isLoadingInvoice = false
            }
        }
    }

}


/*
fun submit() {
        // جلوگیری از ثبت چندباره
        if (isSaving) return

        // بررسی خالی نبودن مبلغ
        if (price.isBlank()) {
            errorMessage = "لطفاً مبلغ هزینه را وارد کنید"
            return
        }

        // تبدیل مبلغ به Long
        val finalPrice = price.toLongOrNull()

        // بررسی معتبر بودن مبلغ
        if (finalPrice == null || finalPrice <= 0L) {
            errorMessage = "مبلغ واردشده معتبر نیست"
            return
        }

        // بررسی انتخاب دسته‌بندی
        if (category.isBlank()) {
            errorMessage = "لطفاً دسته‌بندی را انتخاب کنید"
            return
        }

        // بررسی انتخاب زیر دسته‌بندی
        if (subCategory.isBlank()) {
            errorMessage = "لطفاً زیر‌دسته‌بندی را انتخاب کنید"
            return
        }

        errorMessage = ""
        isSaving = true

        viewModelScope.launch {
            try {
                val isSaved = saveInvoiceUseCase(
                    InvoicesEntity(
                        price = finalPrice,
                        category = category,
                        subCategory = subCategory,
                        des = desc,
                        time = time,
                        persianDate = dateFarsi,
                        date = dateNum
                    )
                )

                if (isSaved) {
                    clearForm()
                    _success.send(Unit)
                } else {
                    errorMessage = "ثبت هزینه انجام نشد. لطفاً دوباره تلاش کنید."
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                errorMessage = "ثبت هزینه با خطا مواجه شد. دوباره تلاش کنید."
            } finally {
                isSaving = false
            }
        }
    }
 */