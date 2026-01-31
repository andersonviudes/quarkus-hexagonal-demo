package com.hexagonal.app

import com.hexagonal.domain.port.input.UserInputPort
import com.hexagonal.domain.port.output.UserOutputPort
import com.hexagonal.domain.usecase.UserUseCase
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.inject.Produces

@ApplicationScoped
class BeanFactory {

    @Produces
    @ApplicationScoped
    fun userInputPort(userOutputPort: UserOutputPort): UserInputPort {
        return UserUseCase(userOutputPort)
    }
}