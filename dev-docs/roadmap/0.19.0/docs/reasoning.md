# 0.19.0 reasoning

Home already hides zero balances, so empty token accounts never appear as rows. Their rent stays locked until something closes them. The web wallet already does that from the Tokens heading. This version copies that phone flow onto the Android Assets heading.

The confirm screen is the product confirm. Wallet-driven send on Android already signs from the form with no second approval page. Close-empty follows that path after its own confirm. It does not grow a Settings switch and it does not open `MwaActivity`.

Fees stay on the model send already uses: 5000 lamports per signature and `defaultPriorityFeeLamports` per transaction, after one simulation that sets the version-1 compute-unit limit. The app does not add a Kit resource estimator for this screen.

The scan is separate from holdings. Holdings are allowed to omit zeros. The close list is the chain read of amount `0`.

No new package. Pending bytes stay in the home session.
