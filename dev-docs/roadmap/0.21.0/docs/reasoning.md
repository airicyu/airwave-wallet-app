# 0.21.0 reasoning

The extension's sign approval re-simulates about every 3 seconds. Its failure text lived in a disclosure that was rebuilt whenever the logs changed, so an open detail collapsed and the text the user was reading was replaced. 0.63.0 moved that text into a sheet over the sign shell and froze the text from the click.

This app never gained that 3-second timer. Simulation still runs when the approval opens, when the user taps refresh, and when the user applies a fee edit. The same replacement still happens: the failure block is an in-card disclosure bound to the latest result, and a refresh rebuilds it. The sheet is the same fix. The timer pause and the `BlockhashNotFound` auto-sim stop have nothing to attach to here, so they are not added. The sheet covers Refresh and Apply, so those controls are not tapped while it is open. A simulation already in flight may still paint the card. It must not rewrite the open sheet.

The short line on the card follows the extension: the last `Error:` slice in the kept logs, otherwise a short compact `err`. The sheet holds the pretty-printed `err` and the log tail, which is what Copy writes. RPC and unparseable results have no on-chain `err` and no log sheet on the extension, so they stay a title and a reason. A failed submit is a different block and stays inline.

Approve stays available after a failed simulation, including `BlockhashNotFound`. The mismatch screen still disables it. Nothing in this version writes the approval, the error, or the logs to disk.
