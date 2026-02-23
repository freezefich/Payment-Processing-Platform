export const ROLES = Object.freeze({
    ADMIN: 'ROLE_ADMIN',
    MANAGER: 'ROLE_MANAGER',
    INCIDENT_MANAGER: 'ROLE_INCIDENT_MANAGER',
})

export const ROLE_PRIORITY = [ROLES.ADMIN, ROLES.MANAGER, ROLES.INCIDENT_MANAGER]

export const resolveRole = (roles) => 
    ROLE_PRIORITY.find(r => roles.includes(r)) ?? roles[0]