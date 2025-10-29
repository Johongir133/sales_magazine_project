package uz.zeroone.lessontask

import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.validation.constraints.Size
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.math.BigDecimal
import java.time.LocalDateTime


data class BaseMessage(val code: Int, val message: String?)

class CustomUserDetails(private val user: User) : UserDetails {
    override fun getAuthorities(): MutableCollection<out GrantedAuthority> =
        mutableListOf(SimpleGrantedAuthority(user.role.name))

    override fun getPassword(): String = user.password
    override fun getUsername(): String = user.username
    override fun isAccountNonExpired(): Boolean = true
    override fun isAccountNonLocked(): Boolean = true
    override fun isCredentialsNonExpired(): Boolean = true
    override fun isEnabled(): Boolean = true

    fun getId(): Long = user.id!!
    fun getRoleName(): String = user.role.name
    fun getUser(): User = user
}


data class UserRegisterDto(
    val username: String,
    val password: String,
    val fullName: String,
    val balance: BigDecimal? = BigDecimal.ZERO,
    val role: Role? = Role.USER,
)

data class UserCreateRequest(
    val fullName: String,
    @field:Size(min = 8, max = 12)
    val username: String,
    val password: String,
    val balance: BigDecimal? = BigDecimal.ZERO,
    val role: Role? = Role.USER,
) {
    fun toEntity(): User {
        return User(fullName = fullName, username = username, password = password, balance = balance, role = Role.USER)
    }
}

data class UserResponse(
    val id: Long,
    val fullName: String,
    val username: String,
    val password: String,
    val balance: BigDecimal,
) {
    companion object {
        fun toResponse(user: User): UserResponse {
            user.run {
                return UserResponse(
                    id!!, fullName, username, password, balance!!
                )
            }
        }
    }
}

data class UserUpdateRequest(
    val fullName: String?,
    @field:Size(min = 8, max = 12)
    val username: String?,
    val password: String?,
    val balance: BigDecimal?,

    )

data class CategoryCreateRequest(
    @field:Size(min = 3, max = 100)
    val name: String,

    val orders: Long,

    @field:Size(max = 100)
    val description: String? = null,
) {
    fun toEntity(): Category {
        return Category(name, orders, description)
    }
}

data class CategoryResponse(
    val id: Long,
    val name: String,
    val orders: Long,
    val description: String?,
) {
    companion object {
        fun toResponse(category: Category): CategoryResponse {
            category.run {
                return CategoryResponse(id!!, name, orders, description)
            }
        }
    }
}

data class CategoryUpdateRequest(
    @field:Size(min = 3, max = 100)
    val name: String?,
    val orders: Long?,
    @field:Size(max = 100)
    val description: String? = null,
)


data class ProductCreateRequest(
    @field:Size(min = 5, max = 100)
    val name: String,
    val count: Long,
    val price: Double,
    val categoryId: Long,
) {
    fun toEntity(category: Category): Product {
        return Product(name, count, price = price, category)
    }
}

data class ProductResponse(
    val id: Long,
    val name: String,
    val count: Long,
    val price: Double,
    val categoryId: Long,
    val categoryName: String,
) {
    companion object {
        fun toDto(product: Product): ProductResponse {
            return ProductResponse(
                id = product.id!!,
                name = product.name,
                count = product.count,
                price = product.price,
                categoryId = product.category.id!!,
                categoryName = product.category.name
            )
        }
    }
}


data class ProductUpdateRequest(
    @field:Size(min = 5, max = 100)
    val name: String?,

    val count: Long?,
    val price: Double?,
    val categoryId: Long?,
)

data class TransactionCreateRequest(
    val userId: Long,
    val items: List<TransactionItemCreateRequest>,
)


data class TransactionResponse(
    val id: Long,
    val userId: Long,
    val totalAmount: BigDecimal,
    val items: List<TransactionItemResponse>,
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm")
    val createdAt: LocalDateTime,

    ) {
    companion object {
        fun toDto(transactionItem: List<TransactionItem>, transaction: Transaction): TransactionResponse {
            return TransactionResponse(
                id = transaction.id!!,
                userId = transaction.user.id!!,
                totalAmount = transaction.totalAmount,
                items = transactionItem.map {
                    TransactionItemResponse.toDto(it)
                },
                createdAt = transaction.date
            )
        }
    }
}


data class TransactionItemCreateRequest(
    val productId: Long,
    @field:Size(min = 1)
    val quantity: Long,
)

data class TransactionItemResponse(
    val productId: Long,
    val count: Long,
    val amount: BigDecimal,
    val totalAmount: BigDecimal,
) {
    companion object {
        fun toDto(transactionItem: TransactionItem): TransactionItemResponse {
            transactionItem.run {
                return TransactionItemResponse(
                    productId = transactionItem.product.id!!,
                    count = transactionItem.count,
                    amount = transactionItem.amount,
                    totalAmount = transactionItem.amount
                )
            }
        }
    }
}

data class UserPaymentResponse(
    val id: Long,
    val userId: Long,
    val amount: BigDecimal,
    @JsonFormat(pattern = "dd.MM.yyyy HH:mm")
    val date: LocalDateTime,
) {
    companion object {
        fun toDto(userPaymentTransaction: UserPaymentTransaction): UserPaymentResponse {
            return UserPaymentResponse(
                id = userPaymentTransaction.id!!,
                userId = userPaymentTransaction.user.id!!,
                amount = userPaymentTransaction.amount,
                date = userPaymentTransaction.date
            )
        }
    }
}

