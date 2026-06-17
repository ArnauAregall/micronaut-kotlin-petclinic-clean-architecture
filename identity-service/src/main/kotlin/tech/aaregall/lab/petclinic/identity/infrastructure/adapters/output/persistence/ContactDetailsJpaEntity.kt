package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.output.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import jakarta.validation.constraints.NotNull
import java.util.UUID

@Entity
@Table(name = "contact_details")
internal class ContactDetailsJpaEntity(

    @Id
    val identityId: UUID,

    @NotNull
    @Column(name = "email")
    var email: String,

    @NotNull
    @Column(name = "phone_number")
    var phoneNumber: String,

    @Column(name = "address_line")
    var addressLine: String? = null,

    @Column(name = "address_city")
    var addressCity: String? = null,

    @Column(name = "address_state")
    var addressState: String? = null,

    @Column(name = "address_postal_code")
    var addressPostalCode: String? = null,

    @Column(name = "address_country_code")
    var addressCountryCode: String? = null,

    @NotNull
    @Column(name = "created_by")
    internal var createdBy: UUID = SYSTEM_ACCOUNT_AUDIT_ID,

    @OneToOne
    @JoinColumn(name = "identity_id", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
    internal var identity: IdentityJpaEntity? = null

)