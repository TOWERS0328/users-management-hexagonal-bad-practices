package com.jcaa.usersmanagement.application.service.mapper;

import com.jcaa.usersmanagement.application.service.dto.command.CreateUserCommand;
import com.jcaa.usersmanagement.application.service.dto.command.DeleteUserCommand;
import com.jcaa.usersmanagement.application.service.dto.command.UpdateUserCommand;
import com.jcaa.usersmanagement.application.service.dto.query.GetUserByIdQuery;
import com.jcaa.usersmanagement.domain.enums.UserRole;
import com.jcaa.usersmanagement.domain.enums.UserStatus;
import com.jcaa.usersmanagement.domain.model.UserModel;
import com.jcaa.usersmanagement.domain.valueobject.UserEmail;
import com.jcaa.usersmanagement.domain.valueobject.UserId;
import com.jcaa.usersmanagement.domain.valueobject.UserName;
import com.jcaa.usersmanagement.domain.valueobject.UserPassword;
import java.util.Objects;

/**
 * Mapper de la capa de aplicación.
 *
 * CORRECCIONES APLICADAS:
 * 1. Regla 24 (Consistencia semántica): Unificado el nombre de la variable
 *    de email a "userEmail" en ambos métodos (fromCreateCommandToModel y
 *    fromUpdateCommandToModel). El mismo concepto debe llamarse igual siempre.
 *
 * 2. Regla 21 (No retornar códigos de error): Eliminado el retorno de -1
 *    en roleToCode(). Ahora lanza IllegalArgumentException con mensaje claro
 *    cuando el rol es inválido, en lugar de retornar un valor mágico ambiguo.
 *
 * REGLAS DE CLEAN CODE APLICADAS:
 * - Regla 24: Consistencia semántica — usar los mismos términos para los
 *   mismos conceptos en todo el proyecto.
 * - Regla 21: No usar códigos especiales de error — preferir excepciones
 *   con semántica clara sobre valores mágicos (-1, null, 0).
 *
 * NOTA: La mutabilidad de UserModel (Regla 15) debe corregirse en la
 * propia clase UserModel cambiando @Data por @Value.
 */
public class UserApplicationMapper {

    public static UserModel fromCreateCommandToModel(final CreateUserCommand command) {
        final String userId = command.id();
        final String userName = command.name();
        final String userEmail = command.email();
        final String userPass = command.password();
        final String userRole = command.role();

        return UserModel.create(
            new UserId(userId),
            new UserName(userName),
            new UserEmail(userEmail),
            UserPassword.fromPlainText(userPass),
            UserRole.fromString(userRole));
    }

    public static UserModel fromUpdateCommandToModel(
            final UpdateUserCommand command, final UserPassword currentPassword) {

        final UserPassword passwordToUse = resolvePassword(command.password(), currentPassword);
        final String userEmail = command.email();

        return new UserModel(
            new UserId(command.id()),
            new UserName(command.name()),
            new UserEmail(userEmail),
            passwordToUse,
            UserRole.fromString(command.role()),
            UserStatus.fromString(command.status()));
    }

    private static UserPassword resolvePassword(final String newPassword, final UserPassword currentPassword) {
        if (Objects.isNull(newPassword) || newPassword.isBlank()) {
            return currentPassword;
        }
        return UserPassword.fromPlainText(newPassword);
    }

    public static UserId fromGetUserByIdQueryToUserId(final GetUserByIdQuery query) {
        return new UserId(query.id());
    }

    public static UserId fromDeleteCommandToUserId(final DeleteUserCommand command) {
        return new UserId(command.id());
    }

    /**
     * Convierte un rol en su código numérico correspondiente.
     *
     * @param role el nombre del rol (ADMIN, MEMBER, REVIEWER)
     * @return el código numérico del rol (1, 2, 3)
     * @throws IllegalArgumentException si el rol es nulo, vacío o desconocido
     */
    public static int roleToCode(final String role) {
        if (Objects.isNull(role) || role.isBlank()) {
            throw new IllegalArgumentException("Role must not be null or blank");
        }
        if ("ADMIN".equalsIgnoreCase(role)) {
            return 1;
        }
        if ("MEMBER".equalsIgnoreCase(role)) {
            return 2;
        }
        if ("REVIEWER".equalsIgnoreCase(role)) {
            return 3;
        }
        throw new IllegalArgumentException("Unknown role: " + role);
    }
}