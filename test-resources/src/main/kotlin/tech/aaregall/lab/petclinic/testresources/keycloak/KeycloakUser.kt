package tech.aaregall.lab.petclinic.testresources.keycloak

enum class KeycloakUser(val username: String, val password: String) {
    SYSTEM_TEST_USER("system_test_user", "system_test_user"),
    VET_TEST_USER("vet_test_user", "system_test_user"),
    ADMIN_TEST_USER("admin_test_user", "system_test_user")
}