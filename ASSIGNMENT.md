# Technical Assignment – User Policy Management

## 1. Objective

Develop a REST application for managing users and policies. The application must determine which policies apply to each user and maintain the corresponding policy assignments.

The requirements intentionally leave some implementation details open. The implementation should follow SOLID principles.

## 2. Functional Requirements

### 2.1. User Management

The application must support managing users with the following attributes:

| Attribute | Description |
| --- | --- |
| `name` | Username |
| `firstName` | First name |
| `lastName` | Last name |
| `emailAddress` | Email address |
| `organizationUnit` | Collection of organizational units |
| `birthDate` | Date of birth |
| `registeredOn` | Registration date |

Example user:

```json
{
  "name": "jdoe",
  "firstName": "John",
  "lastName": "Doe",
  "emailAddress": "jdoe@example.com",
  "organizationUnit": [
    "Software Development",
    "Support"
  ],
  "birthDate": "2007-09-07",
  "registeredOn": "2024-05-07"
}
```

### 2.2. Policy Management

Policies are configuration objects that define one or more rules (conditions) identifying the users to whom a policy applies.

The following examples illustrate the expected policy structure and rule types.

#### Younger Than

Applies to users younger than the specified age.

```json
{
  "id": "underaged",
  "name": "Underaged User",
  "youngerThan": {
    "value": 18
  }
}
```

#### Email Domain Is

Applies to users whose email address belongs to the specified domain.

```json
{
  "id": "internal-user",
  "name": "Internal User",
  "emailDomainIs": {
    "value": "example.com"
  }
}
```

#### Is Member Of

Applies to users who belong to the specified organizational unit.

```json
{
  "id": "developer-full-access",
  "name": "Developer (Full Access)",
  "isMemberOf": {
    "value": "Software Development"
  }
}
```

### 2.3. Policy Assignment

The IDs of applicable policies must be stored as part of the user object in the `policy` attribute.

Example of a user with assigned policies:

```json
{
  "name": "jdoe",
  "firstName": "John",
  "lastName": "Doe",
  "emailAddress": "jdoe@example.com",
  "organizationUnit": [
    "Software Development",
    "Support"
  ],
  "birthDate": "2007-09-07",
  "registeredOn": "2024-05-07",
  "policy": [
    "underaged",
    "internal-user",
    "developer-full-access"
  ]
}
```

The example illustrates the response structure. Actual age-based policy assignments depend on the date of evaluation.

### 2.4. Automatic Policy Recalculation

The application must recompute applicable policies when:

- A new policy is created.
- An existing policy is updated.
- An existing user is updated.

After recalculation, the user's policy assignments must reflect the applicable policies.

