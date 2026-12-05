package com.airwave.wallet.shell

/** Names the shell screen WalletApp should show. */
enum class Route { Setup, Unlock, Lead, Generate, Home, Approval }

/** Names the selected Home bottom tab. */
enum class Tab { Assets, Activity }

/** Names a screen pushed on the home stack from the hamburger menu. */
enum class HomeDestination {
    Accounts,
    AddAccount,
    ImportChooser,
    AddBurner,
    GenerateSeed,
    ImportMnemonic,
    ImportSecret,
    WatchAddress,
    CombinedCreate,
    CombinedAdd,
    CombinedPaste,
    CombinedLocal,
    CombinedManage,
    AccountManage,
    AccountReveal,
    CombinedMembers,
    AddressBook,
    AddressBookAdd,
    AddressBookRename,
    EmptyConnected,
    EmptyAbout,
    Network,
    SettingsHub,
    Language,
    Rpc,
    ApiKeys,
    AiSettings,
    TxFee,
    WalletLockSettings,
    TokenDetail,
    TokenSend,
    SendPickAddress,
    CloseEmptyPick,
    CloseEmptyConfirm,
    CloseEmptySending,
    CloseEmptyResult,
}
