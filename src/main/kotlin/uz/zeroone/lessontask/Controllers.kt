package uz.zeroone.lessontask

import jakarta.validation.Valid
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("auth")
class AuthController(
    private val authService: AuthService,
) {
    @PostMapping("register")
    fun register(@RequestBody request: UserRegisterDto)= authService.register(request)
    }

@RestController
@RequestMapping("api/users")
class UsersController(
    private val userService: UserService,

    ) {
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    fun create(@RequestBody @Valid request: UserCreateRequest) = userService.create(request)

    @GetMapping
    fun getAll(pageable: Pageable) = userService.getAll(pageable)

    @GetMapping("{id}")
    fun getOne(@PathVariable id: Long) = userService.getOne(id)

    @PutMapping("{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun update(@PathVariable id: Long, @RequestBody @Valid request: UserUpdateRequest) = userService.update(id, request)

    @DeleteMapping("{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun delete(@PathVariable id: Long) = userService.delete(id)
}

@RestController
@RequestMapping("api/category")
class CategoryController(
    private val categoryService: CategoryService,
) {
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    fun create(@RequestBody @Valid request: CategoryCreateRequest) = categoryService.create(request)

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun getAll(pageable: Pageable) = categoryService.getAll(pageable)

    @GetMapping("{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun getOne(@PathVariable id: Long) = categoryService.getOne(id)

    @PutMapping("{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun update(@PathVariable id: Long, @RequestBody @Valid request: CategoryUpdateRequest) =
        categoryService.update(id, request)

    @DeleteMapping("{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun delete(@PathVariable id: Long) = categoryService.delete(id)
}

@RestController
@RequestMapping("api/product")
class ProductController(
    private val productService: ProductService,
) {
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    fun create(@RequestBody @Valid request: ProductCreateRequest) = productService.create(request)

    @GetMapping
    @PreAuthorize("hasAnyAuthority( 'ADMIN','USER')")
    fun getAll(pageable: Pageable) = productService.getAll(pageable)

    @GetMapping("{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun getOne(@PathVariable id: Long) = productService.getOne(id)

    @PutMapping("{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun update(@PathVariable id: Long, @RequestBody @Valid request: ProductUpdateRequest) =
        productService.update(id, request)

    @DeleteMapping("{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun delete(@PathVariable id: Long) = productService.delete(id)
}

@RestController
@RequestMapping("api/transaction")
class TransactionController(
    private val transactionService: TransactionService,
) {
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun create(@RequestBody @Valid request: TransactionCreateRequest) = transactionService.create(request)

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    fun getAll(pageable: Pageable) = transactionService.getAll(pageable)

    @GetMapping("{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun getOne(@PathVariable id: Long) = transactionService.getOne(id)

    @GetMapping("add/deposit/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun addDepositUser(@PathVariable userId: Long, @RequestParam amount: BigDecimal): UserPaymentResponse =
        transactionService.addDepositUser(userId, amount)

    @GetMapping("balance/history/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun getBalanceHistory(@PathVariable userId: Long, pageable: Pageable): Page<UserPaymentResponse> =
        transactionService.getBalanceHistory(userId, pageable)

    @GetMapping("user/transaction/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun getUserTransactions(@PathVariable userId: Long, pageable: Pageable): Page<TransactionResponse> =
        transactionService.getUserTransactions(userId, pageable)

    @GetMapping("all/user/transaction")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun getAllUserTransactionForAdmin(pageable: Pageable): Page<TransactionResponse> =
        transactionService.getAllUserTransactionForAdmin(pageable)

    @GetMapping("payment/history/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    fun getPaymentHistoryForUser(@PathVariable userId: Long, pageable: Pageable): Page<UserPaymentResponse> =
        transactionService.getPaymentHistoryForUser(userId, pageable)

    @GetMapping("transaction/item/{transactionId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    fun getTransactionItems(@PathVariable transactionId: Long): List<TransactionItemResponse> =
        transactionService.getTransactionItems(transactionId)
}

@ControllerAdvice
class GlobalExceptionHandler(
    private val messageSource: ResourceBundleMessageSource,
) {
    @ExceptionHandler(LessonCrudTaskExceptionHandler::class)
    fun handleCustomExceptions(exception: LessonCrudTaskExceptionHandler): ResponseEntity<BaseMessage> {
        return ResponseEntity.badRequest().body(exception.getErrorMessage(messageSource))
    }
}

