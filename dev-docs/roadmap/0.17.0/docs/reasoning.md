# 0.17.0 reasoning

0.14.0 stores address cards in file order and appends new ones. The web wallet 0.43.0 lets the user drag that order. The phone pack has no management frame, so this version keeps the 0.14.0 row and adds the web grip on the leading edge.

The drag starts only on the grip, after 8dp of movement, so copy, rename, and delete keep their taps. The drag state stays on the list. Release writes a permutation of the existing ids through the same file. The same order does not write. A bad order does not write and does not add a string. The top half of a card inserts before it and the bottom half inserts after it. The list scrolls with the pointer. The send picker shows the new order and does not gain a grip.

Dropped: `.sns` targets, editing an address, and dragging any list other than the menu address book.
