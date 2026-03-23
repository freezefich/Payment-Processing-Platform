export const ROLES = Object.freeze({
    ADMIN: 'ROLE_ADMIN',
    MANAGER: 'ROLE_MANAGER',
    INCIDENT_MANAGER: 'ROLE_INCIDENT_MANAGER',
})

export const ROLE_LABELS = Object.freeze({
    [ROLES.ADMIN]: 'Администратор',
    [ROLES.MANAGER]: 'Менеджер',
    [ROLES.INCIDENT_MANAGER]: 'Менеджер инцидентов',
})

