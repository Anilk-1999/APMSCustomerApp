# Product Module — controls with no resource-id

Read off the live screens on 2026-10-06 (`target/ids/products-*.xml`, `productscrap-*.xml`,
`productsections-*.xml`, `productdropdown-*.xml`). Every control listed here has no
`resource-id`, so automation has to fall back to its caption, its hint or its position.

## Products list

- Search input field
- Search close X
- Sort options
- Filter options
- Empty state ("No results found")

## Add New Product popup

- Submit button
- Raw Materials section label
- Machine Subscription section row
- Machine Subscription "+" button
- Upload PDF section row
- Upload PDF button
- Product Group dropdown option values
- Product UOM dropdown option values
- Conversion UOM dropdown option values
- Dropdown overlay search field
- Status (Active / Inactive)

## Edit Product popup

- Save button
- Latest Conversion Value field
- Raw Materials section label
- Machine Subscription section row and "+" button
- Upload PDF row and button
- Raw material row delete icons
- Machine row delete icons
- Dropdown option values
- Status (Active / Inactive)

## View Product popup

- Product Name
- Product Code
- Product Group
- Description
- Product UOM
- Conversion Value
- Conversion UOM
- Product ID (#PSA…)
- Status
- Raw Materials list rows
- Machine Subscription list rows
- Uploaded PDF
- Duplicate button

## Scrap Subscription popup

- Subscribed scrap rows (#SCA…)
- Note text

## Select Scraps bottom sheet

- Dismiss / scrim

---

## Ids the app DOES publish (for reference)

| Screen | Ids |
|---|---|
| Products list | `product_addBtn`, `product_searchBtn`, `product_sortBtn`, `product_filterBtn`, `productWidget_card_<id>` |
| Row swiped | `productWidget_editBtn_<id>`, `productWidget_deleteBtn_<id>`, `productWidget_duplicateBtn_<id>` |
| Add / Edit popup | `addProduct_productNameField`, `_productCodeField`, `_descriptionField`, `_conversionValueField`, `_productGroupDropdown`, `_uomDropdown`, `_conversionUomDropdown`, `_editImageBtn`, `_addRawMaterialBtn`, `popupTitleMain_close` |
| View popup | `popupTitleMain_close` |
| Action Menus | `mainBottomSheet_scrapSubscription`, `mainBottomSheet_machineAndPppSubscription` |
| Scrap Subscription popup | `popupTitle_close`, `productToScrapSubs_addBtn`, `productToScrapSubs_removeBtn_<SCRAP CODE>`, `productToScrapSubs_submitBtn` |
| Select Scraps sheet | `scrapSubsSheet_searchInput`, `_selectAllBtn`, `_itemRow_<id>`, `_itemCheckbox_<id>`, `_submitBtn` |
| Raw Material sheet | `rawMaterialSelection_searchInput`, `_selectAllBtn`, `_itemRow_<id>`, `_itemCheckbox_<id>`, `_submitBtn` |
| Machine sheet | `productMcList_searchInput`, `_selectAllBtn`, `_itemRow_<id>`, `_itemCheckbox_<id>`, `_submitBtn` |

## Two app defects worth raising alongside the ids

1. **A subscribed scrap row has no enable toggle.** The row carries a remove icon and nothing
   else, so there is no enable state to set or read. One scenario is tagged `@appfieldmissing`
   pending an answer on whether the toggle was dropped or never built.
2. **Submit in the Add New Product popup reports bounds that are offset from where it is drawn.**
   A tap anchored to the Submit element lands on a dropdown row further up the form and opens
   that dropdown. The same defect is already recorded for the subscription dialogs. It breaks
   screen readers and switch access, not just automation.
