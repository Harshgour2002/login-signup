package com.example.LibraryAuthApplication.user;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class RbacSeeder implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    public RbacSeeder(PermissionRepository permissionRepository, RoleRepository roleRepository) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        Permission userRead = permission(PermissionName.USER_READ);
        Permission userWrite = permission(PermissionName.USER_WRITE);
        Permission userDelete = permission(PermissionName.USER_DELETE);
        Permission roleRead = permission(PermissionName.ROLE_READ);
        Permission roleWrite = permission(PermissionName.ROLE_WRITE);
        Permission auditRead = permission(PermissionName.AUDIT_READ);

        role(RoleName.ROLE_USER, Set.of(userRead));
        role(RoleName.ROLE_MANAGER, Set.of(userRead, userWrite, auditRead));
        role(RoleName.ROLE_ADMIN, Set.of(userRead, userWrite, userDelete, roleRead, roleWrite, auditRead));
        role(RoleName.ROLE_SUPER_ADMIN, Set.of(userRead, userWrite, userDelete, roleRead, roleWrite, auditRead));
    }

    private Permission permission(PermissionName permissionName) {
        return permissionRepository.findByName(permissionName)
                .orElseGet(() -> permissionRepository.save(Permission.builder().name(permissionName).build()));
    }

    private void role(RoleName roleName, Set<Permission> permissions) {
        Role role = roleRepository.findByName(roleName)
                .orElse(Role.builder().name(roleName).build());
        role.setPermissions(permissions);
        roleRepository.save(role);
    }
}
