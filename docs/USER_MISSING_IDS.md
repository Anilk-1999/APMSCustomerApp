# Users module - controls with NO resource-id

Build 1.0.20/35, read from live screen dumps.
The Users LIST screen publishes ids (bottomBarConf_*, userCard_item_*, userPage_sortBtn,
userPage_filterBtn, filterWidget_*, popupTitle_close, common_backButton).
Every screen listed below publishes NONE.


## ADD NEW USER (20)

- User Name *
- Email ID *
- Phone No *
- Emergency No
- Emp Code
- Blood Group *
- Date of Birth
- Date of Joining
- Address Line I
- Address Line II
- Pin Code
- City
- State
- Country
- Roles *
- Maintenance
- Production Approval
- Quality analyst
- Product Setup Approver
- Submit

## EDIT USER (20)

- User Name *
- Email ID *
- Phone No *
- Emergency No
- Emp Code
- Blood Group *
- Date of Birth
- Date of Joining
- Address Line I
- Address Line II
- Pin Code
- City
- State
- Country
- Roles *
- Maintenance
- Production Approval
- Quality analyst
- Product Setup Approver
- Save

## VIEW USER (9) - top of screen only; the fields below the fold were not dumped

- User Name *
- Email ID *
- Phone No
- Emergency No
- Emp Code
- Date of Birth
- Date of Joining
- Address Line I
- Duplicate

## ACTION MENUS (2)

- Machine Subscription
- Unit Subscription

## MACHINE SUBSCRIPTION popup (1) - plus the unlabelled close X and the '+' beside 'Add Machines'

- Submit

## UNIT SUBSCRIPTION popup (0) - read-only; close X is unlabelled


## BLOOD GROUP dropdown (8)

- A+
- A-
- AB+
- AB-
- B+
- B-
- O+
- O-

## ROLES dropdown (5)

- Maintenance
- Admin
- Manager
- Super Admin
- Supervisor

---

**Total: 65 controls need a resource-id.**
