The change does what was asked, and I found nothing in it that would cause harm. All unit tests pass, including the 6 new graph tests, and I left the code unchanged.

- **Limited space for marks:** at most two marks can now lift any bar, so the scale stays above zero however many coupons are used.
- **Piles:** coupons stacked at the same spot share one ticket. A very tall pile can still shrink other bars, because its minutes really do take up that much height, but it no longer loses room to one ticket per coupon.
- **Missing marks:** some crowded layouts can leave a ticket or star off. The description already says so.
- **Data and access:** only drawing code changed, so stored minutes, counting rules and the screen-reader coupon count are unaffected.

{"problems": []}