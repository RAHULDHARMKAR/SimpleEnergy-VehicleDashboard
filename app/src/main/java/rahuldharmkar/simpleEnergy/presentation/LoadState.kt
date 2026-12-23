package rahuldharmkar.simpleEnergy.presentation

/** A refresh may coexist with previously loaded content. */
data class LoadState<T>(
    val data: T? = null,
    val loading: Boolean = true,
    val error: LoadError? = null,
)

enum class LoadError { CONNECTION, NOT_FOUND, SERVICE, INVALID_REQUEST, INVALID_DATA }
