package uz.zeroone.lessontask

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Service
class CustomUserDetailsService(private val userRepository: UserRepository) : UserDetailsService {
    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUsernameAndDeletedFalse(username)
            ?: throw UserNotFoundException()
        return CustomUserDetails(user)
    }
}
interface AuthService {
    fun register(request:UserRegisterDto):String
}
@Service
class AuthServiceImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: BCryptPasswordEncoder
) : AuthService {
    override fun register(request:UserRegisterDto):String {
            if (userRepository.findByUsernameAndDeletedFalse(request.username) != null) {
                throw UsernameAlreadyExistsException()
            }
            val encodedPassword = passwordEncoder.encode(request.password)

            val user = User(
                username = request.username,
                password = encodedPassword,
                fullName = request.fullName,
                balance = request.balance,
                role = Role.USER
            )
            userRepository.save(user)
            return "User registered successfully!"
        }
    }
interface UserService {
    fun create(request: UserCreateRequest)
    fun getAll(pageable: Pageable): Page<UserResponse>
    fun getOne(id: Long): UserResponse
    fun update(id: Long, request: UserUpdateRequest): UserResponse
    fun delete(id: Long)
}

@Service
class UserServiceImpl(
    val userRepository: UserRepository,
    val passwordEncoder: BCryptPasswordEncoder,
) : UserService {
    override fun create(request: UserCreateRequest) {
        request.run {
            val user = userRepository.findByUsernameAndDeletedFalse(username)
            if (user != null)
                throw UsernameAlreadyExistsException()
        }
        val user = request.toEntity()
        user.password = passwordEncoder.encode(user.password)
        userRepository.save(user)
    }

    override fun getAll(pageable: Pageable): Page<UserResponse> {
        return userRepository.findAllNotDeleted(pageable).map {
            UserResponse.toResponse(it)
        }
    }

    override fun getOne(id: Long): UserResponse {
        return userRepository.findByIdAndDeletedFalse(id)?.let {
            UserResponse.toResponse(it)
        } ?: throw UserNotFoundException()
    }

    @Transactional
    override fun update(id: Long, request: UserUpdateRequest): UserResponse {
        val user = userRepository.findByIdAndDeletedFalse(id) ?: throw UserNotFoundException()

        request.fullName?.let { user.fullName = it }
        request.username?.let { newUserName ->
            val exciteUser = userRepository.findByUsernameAndDeletedFalse(newUserName)
            if (exciteUser != null && exciteUser.id != user.id) {
                throw UsernameAlreadyExistsException()
            }
            user.username = newUserName
        }
        request.password?.let { user.password = it }
        user.modifiedDate = Date()
        request.balance?.let { user.balance = it }
        return UserResponse.toResponse(user)
    }

    @Transactional
    override fun delete(id: Long) {
        userRepository.trash(id) ?: throw UserNotFoundException()
    }
}

interface CategoryService {
    fun create(request: CategoryCreateRequest)
    fun getAll(pageable: Pageable): Page<CategoryResponse>
    fun getOne(id: Long): CategoryResponse
    fun update(id: Long, request: CategoryUpdateRequest)
    fun delete(id: Long)
}

@Service
class CategoryServiceImpl(private val categoryRepository: CategoryRepository) : CategoryService {
    override fun create(request: CategoryCreateRequest) {
        request.toEntity().let {
            categoryRepository.save(it)
        }
    }

    override fun getAll(pageable: Pageable): Page<CategoryResponse> {
        return categoryRepository.findAllNotDeleted(pageable).map { CategoryResponse.toResponse(it) }
    }

    override fun getOne(id: Long): CategoryResponse {
        val category = categoryRepository.findByIdAndDeletedFalse(id) ?: throw CategoryNotFoundException()
        return CategoryResponse.toResponse(category)
    }

    @Transactional
    override fun update(id: Long, request: CategoryUpdateRequest) {
        val category = categoryRepository.findByIdAndDeletedFalse(id) ?: throw CategoryNotFoundException()
        request.run {
            name?.let { category.name = it }
            orders?.let { category.orders = it }
            description?.let { category.description = it }
        }
        categoryRepository.save(category)
    }

    @Transactional
    override fun delete(id: Long) {
        categoryRepository.trash(id) ?: throw CategoryNotFoundException()
    }
}

interface ProductService {
    fun create(request: ProductCreateRequest)
    fun getAll(pageable: Pageable): Page<ProductResponse>
    fun getOne(id: Long): ProductResponse
    fun update(id: Long, request: ProductUpdateRequest)
    fun delete(id: Long)
}

@Service
class ProductServiceImpl(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
) : ProductService {
    override fun create(request: ProductCreateRequest) {
        val category = categoryRepository.findByIdAndDeletedFalse(request.categoryId)
            ?: throw CategoryNotFoundException()
        val product = request.toEntity(category)
        productRepository.save(product)
    }

    override fun getAll(pageable: Pageable): Page<ProductResponse> {
        return productRepository.findAllNotDeleted(pageable).map {
            ProductResponse.toDto(it)
        }
    }

    override fun getOne(id: Long): ProductResponse {
        val product = productRepository.findByIdAndDeletedFalse(id) ?: throw ProductNotFoundException()
        return ProductResponse.toDto(product)
    }

    @Transactional
    override fun update(id: Long, request: ProductUpdateRequest) {
        val product = productRepository.findByIdAndDeletedFalse(id) ?: throw ProductNotFoundException()
        request.run {
            name?.let { product.name = it }
            count?.let { product.count = it }
            price?.let { product.price = it }
            categoryId?.let { categoryId ->
                val category =
                    categoryRepository.findByIdAndDeletedFalse(categoryId) ?: throw CategoryNotFoundException()
                product.category = category
            }
        }
        productRepository.save(product)
    }

    @Transactional
    override fun delete(id: Long) {
        productRepository.trash(id) ?: throw ProductNotFoundException()
    }
}

interface TransactionService {
    fun create(request: TransactionCreateRequest): TransactionResponse
    fun getAll(pageable: Pageable): Page<TransactionResponse>
    fun getOne(id: Long): TransactionResponse
    fun addDepositUser(userId: Long, amount: BigDecimal): UserPaymentResponse
    fun getBalanceHistory(userId: Long, pageable: Pageable): Page<UserPaymentResponse>
    fun getUserTransactions(userId: Long, pageable: Pageable): Page<TransactionResponse>
    fun getAllUserTransactionForAdmin(pageable: Pageable): Page<TransactionResponse>
    fun getPaymentHistoryForUser(userId: Long, pageable: Pageable): Page<UserPaymentResponse>
    fun getTransactionItems(transactionId: Long): List<TransactionItemResponse>

}

@Service
@Transactional
class TransactionServiceImpl(
    private val transactionRepository: TransactionRepository,
    private val userRepository: UserRepository,
    private val userPaymentTransactionRepository: UserPaymentTransactionRepository,
    private val transactionItemRepository: TransactionItemRepository,
    private val productRepository: ProductRepository,
) : TransactionService {
    override fun create(request: TransactionCreateRequest): TransactionResponse {
        val user = userRepository.findByIdAndDeletedFalse(request.userId) ?: throw UserNotFoundException()
        val transaction = Transaction(
            user = user,
            totalAmount = BigDecimal.ZERO,
            date = LocalDateTime.now()
        )
        transactionRepository.save(transaction)

        val items = request.items.map { item ->
            val product = productRepository.findByIdAndDeletedFalse(item.productId)
                ?: throw ProductNotFoundException()
            if (item.quantity > product.count) {
                throw LessProductThanRequiredException()
            }
            val total = product.price * item.quantity
            product.count -= item.quantity
            productRepository.save(product)
            TransactionItem(
                product = product,
                count = item.quantity,
                amount = product.price.toBigDecimal(),
                totalAmount = total.toBigDecimal(),
                transaction = transaction
            )
        }
        transaction.totalAmount = items.sumOf { it.totalAmount }

        if (user.balance!! < transaction.totalAmount) {
            throw UserBalanceNotEnoughException()
        }
        transactionItemRepository.saveAll(items)
        transactionRepository.save(transaction)
        user.balance = user.balance!! - transaction.totalAmount
        userRepository.save(user)
        return TransactionResponse.toDto(items, transaction)
    }

    override fun getAll(pageable: Pageable): Page<TransactionResponse> {
        return transactionRepository.findAll(pageable).map {
            val items = transactionItemRepository.findAllByTransactionId(it.id!!)
            TransactionResponse.toDto(items, it)
        }
    }

    override fun getOne(id: Long): TransactionResponse {
        val transaction = transactionRepository.findByIdAndDeletedFalse(id) ?: throw TransactionNotFoundException()
        val items = transactionItemRepository.findAllByTransactionId(transaction.id!!)
        return TransactionResponse.toDto(items, transaction)
    }

    @Transactional
    override fun addDepositUser(userId: Long, amount: BigDecimal): UserPaymentResponse {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        user.balance = user.balance?.plus(amount)
        userRepository.save(user)

        val payment = UserPaymentTransaction(
            user = user,
            amount = amount,
            date = LocalDateTime.now()
        )
        val saved = userPaymentTransactionRepository.save(payment)
        return UserPaymentResponse.toDto(saved)
    }

    override fun getBalanceHistory(userId: Long, pageable: Pageable): Page<UserPaymentResponse> {
        return userPaymentTransactionRepository.findByUserIdOrderByDateDesc(userId, pageable).map {
            UserPaymentResponse.toDto(it)
        }
    }


    override fun getPaymentHistoryForUser(userId: Long, pageable: Pageable): Page<UserPaymentResponse> {
        return userPaymentTransactionRepository.findByUserIdOrderByDateDesc(userId, pageable)
            .map { UserPaymentResponse.toDto(it) }
    }


    override fun getUserTransactions(userId: Long, pageable: Pageable): Page<TransactionResponse> {
        return transactionRepository.findAllByUserId(userId, pageable).map {
            val items = transactionItemRepository.findAllByTransactionId(it.id!!)
            TransactionResponse.toDto(items, it)
        }
    }

    override fun getTransactionItems(transactionId: Long): List<TransactionItemResponse> {
        val items = transactionItemRepository.findAllByTransactionId(transactionId)
        if (items.isEmpty()) throw ItemsFoundEmptyException()
        return items.map { TransactionItemResponse.toDto(it) }
    }

    override fun getAllUserTransactionForAdmin(pageable: Pageable): Page<TransactionResponse> {
        return transactionRepository.findAll(pageable).map {
            val items = transactionItemRepository.findAllByTransactionId(it.id!!)
            TransactionResponse.toDto(items, it)
        }
    }

}