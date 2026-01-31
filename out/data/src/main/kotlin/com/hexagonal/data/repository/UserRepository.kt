package com.hexagonal.data.repository

import com.hexagonal.data.entity.UserEntity
import io.quarkus.hibernate.reactive.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class UserRepository : PanacheRepositoryBase<UserEntity, UUID>