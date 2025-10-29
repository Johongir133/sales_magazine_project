package uz.zeroone.lessontask


import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.context.support.ResourceBundleMessageSource


sealed class LessonCrudTaskExceptionHandler : RuntimeException() {
    abstract fun errorCode(): ErrorCodes
    open fun getAllArguments(): Array<Any?>? = null

    fun getErrorMessage(resourceBundle: ResourceBundleMessageSource): BaseMessage {
        val message = try {
            resourceBundle.getMessage(
                errorCode().name, getAllArguments(), LocaleContextHolder.getLocale()
            )
        } catch (e: Exception) {
            e.message
        }
        return BaseMessage(errorCode().code, message)
    }
}
class UsernameAlreadyExistsException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.USER_ALREADY_EXISTS
    }
}
class UserNotFoundException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.USER_NOT_FOUND
    }
}
class CategoryNotFoundException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.CATEGORY_NOT_FOUND
    }
}
class CategoryAlreadyExistsException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.CATEGORY_ALREADY_EXISTS
    }
}
class ProductNotFoundException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.PRODUCT_NOT_FOUND
    }
}
class ProductAlreadyExistsException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.PRODUCT_ALREADY_EXISTS
    }
}
class UserBalanceNotEnoughException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.USER_BALANCE_IS_NOT_ENOUGH
    }
}
class TransactionNotFoundException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.TRANSACTION_NOT_FOUND
    }
}
class LessProductThanRequiredException : LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.LESS_PRODUCT_THAN_REQUIRED
    }
}
class ItemsFoundEmptyException: LessonCrudTaskExceptionHandler() {
    override fun errorCode(): ErrorCodes {
        return ErrorCodes.ITEMS_FOUND_EMPTY
    }
}