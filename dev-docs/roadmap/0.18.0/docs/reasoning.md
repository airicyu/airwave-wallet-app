# 0.18.0 reasoning

## What ships

The Activity tab already asks for 20 rows. This version appends the next older page when the bottom of that list is visible, and it stops when a page comes back short or adds nothing new.

## Why

The backlog still records that the tab stops at the latest 20. 0.11.0 already chose the cursor, the error line, and the in-memory list. This version uses those decisions and does not reopen row chrome, icons, or the Helius versus signature-list split.

## Dropped

A larger page, a Load more button, and a history file. Combined accounts still list one address.
