package uz.zeroone.lessontask

import jakarta.persistence.*
import org.hibernate.annotations.ColumnDefault
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import org.springframework.data.jpa.repository.Temporal
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*


@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
class BaseEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
    @CreatedDate @Temporal(TemporalType.TIMESTAMP) var createdDate: Date? = null,
    @LastModifiedDate @Temporal(TemporalType.TIMESTAMP) var modifiedDate: Date? = null,
    @Column(nullable = false) @ColumnDefault(value = "false") var deleted: Boolean = false,
)

@Entity
@Table(name = "users")
class User(
    @Column(nullable = false) var fullName: String,
    @Column(unique = true, nullable = false) var username: String,
    @Column(nullable = false) var password: String,
    var balance: BigDecimal?=BigDecimal.ZERO,
    @Enumerated(EnumType.STRING)  val role:Role,
) : BaseEntity()

@Entity
class Category(
    @Column(nullable = false) var name: String,
    @Column(nullable = false) var orders: Long,
    var description: String?,
) : BaseEntity()

@Entity
class Product(
    @Column(nullable = false) var name: String,
    @Column(nullable = false) var count: Long,
    var  price:Double,
    @ManyToOne(fetch = FetchType.LAZY)
    var category: Category,
) : BaseEntity()

@Entity
class Transaction(
    @ManyToOne(fetch = FetchType.LAZY)
    var user: User,
    @Column(nullable = false) var totalAmount: BigDecimal,
    var date: LocalDateTime=LocalDateTime.now(),
) : BaseEntity()

@Entity
class TransactionItem(
    @ManyToOne(fetch = FetchType.LAZY)
    var product: Product,

    @Column(nullable = false) var count: Long,
    @Column(nullable = false) var amount: BigDecimal,
    @Column(nullable = false) var totalAmount: BigDecimal,

    @ManyToOne(fetch = FetchType.LAZY)
    var transaction: Transaction? = null,
) : BaseEntity()

@Entity
class UserPaymentTransaction(
    @ManyToOne(fetch = FetchType.LAZY)
    var user: User,
    @Column(nullable = false) var amount: BigDecimal,
    var date: LocalDateTime=LocalDateTime.now()
) : BaseEntity()