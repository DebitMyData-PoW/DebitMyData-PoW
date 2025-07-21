22.0 Release Notes
==================

DebitMyData PoW version 22.0 is now available from:

  <https://bitcoincore.org/bin/debitmydata-core-22.0/>

This release includes new features, various bug fixes and performance
improvements, as well as updated translations.

Please report bugs using the issue tracker at GitHub:

  <https://github.com/debitmydata/debitmydata/issues>

To receive security and update notifications, please subscribe to:

  <https://bitcoincore.org/en/list/announcements/join/>

How to Upgrade
==============

If you are running an older version, shut it down. Wait until it has completely
shut down (which might take a few minutes in some cases), then run the
installer (on Windows) or just copy over `/Applications/DebitMyData-Qt` (on Mac)
or `debitmydatad`/`debitmydata-qt` (on Linux).

Upgrading directly from a version of DebitMyData PoW that has reached its EOL is
possible, but it might take some time if the data directory needs to be migrated. Old
wallet versions of DebitMyData PoW are generally supported.

Compatibility
==============

DebitMyData PoW is supported and extensively tested on operating systems
using the Linux kernel, macOS 10.14+, and Windows 7 and newer.  DebitMyData
Core should also work on most other Unix-like systems but is not as
frequently tested on them.  It is not recommended to use DebitMyData PoW on
unsupported systems.

From DebitMyData PoW 22.0 onwards, macOS versions earlier than 10.14 are no longer supported.

Notable changes
===============

P2P and network changes
-----------------------
- Added support for running DebitMyData PoW as an
  [I2P (Invisible Internet Project)](https://en.wikipedia.org/wiki/I2P) service
  and connect to such services. See [i2p.md](https://github.com/debitmydata/debitmydata/blob/22.x/doc/i2p.md) for details. (#20685)
- This release removes support for Tor version 2 hidden services in favor of Tor
  v3 only, as the Tor network [dropped support for Tor
  v2](https://blog.torproject.org/v2-deprecation-timeline) with the release of
  Tor version 0.4.6.  Henceforth, DebitMyData PoW ignores Tor v2 addresses; it
  neither rumors them over the network to other peers, nor stores them in memory
  or to `peers.dat`.  (#22050)

- Added NAT-PMP port mapping support via
  [`libnatpmp`](https://miniupnp.tuxfamily.org/libnatpmp.html). (#18077)

New and Updated RPCs
--------------------

- Due to [BIP 350](https://github.com/debitmydata/bips/blob/master/bip-0350.mediawiki)
  being implemented, behavior for all RPCs that accept addresses is changed when
  a native witness version 1 (or higher) is passed. These now require a Bech32m
  encoding instead of a Bech32 one, and Bech32m encoding will be used for such
  addresses in RPC output as well. No version 1 addresses should be created
  for mainnet until consensus rules are adopted that give them meaning
  (as will happen through [BIP 341](https://github.com/debitmydata/bips/blob/master/bip-0341.mediawiki)).
  Once that happens, Bech32m is expected to be used for them, so this shouldn't
  affect any production systems, but may be observed on other networks where such
  addresses already have meaning (like signet). (#20861)

- The `getpeerinfo` RPC returns two new boolean fields, `bip152_hb_to` and
  `bip152_hb_from`, that respectively indicate whether we selected a peer to be
  in compact blocks high-bandwidth mode or whether a peer selected us as a
  compact blocks high-bandwidth peer. High-bandwidth peers send new block
  announcements via a `cmpctblock` message rather than the usual inv/headers
  announcements. See BIP 152 for more details. (#19776)

- `getpeerinfo` no longer returns the following fields: `addnode`, `banscore`,
  and `whitelisted`, which were previously deprecated in 0.21. Instead of
  `addnode`, the `connection_type` field returns manual. Instead of
  `whitelisted`, the `permissions` field indicates if the peer has special
  privileges. The `banscore` field has simply been removed. (#20755)

- The following RPCs:  `gettxout`, `getrawtransaction`, `decoderawtransaction`,
  `decodescript`, `gettransaction`, and REST endpoints: `/rest/tx`,
  `/rest/getutxos`, `/rest/block` deprecated the following fields (which are no
  longer returned in the responses by default): `addresses`, `reqSigs`.
  The `-deprecatedrpc=addresses` flag must be passed for these fields to be
  included in the RPC response. This flag/option will be available only for this major release, after which
  the deprecation will be removed entirely. Note that these fields are attributes of
  the `scriptPubKey` object returned in the RPC response. However, in the response
  of `decodescript` these fields are top-level attributes, and included again as attributes
  of the `scriptPubKey` object. (#20286)

- When creating a hex-encoded debitmydata transaction using the `debitmydata-tx` utility
  with the `-json` option set, the following fields: `addresses`, `reqSigs` are no longer
  returned in the tx output of the response. (#20286)

- The `listbanned` RPC now returns two new numeric fields: `ban_duration` and `time_remaining`.
  Respectively, these new fields indicate the duration of a ban and the time remaining until a ban expires,
  both in seconds. Additionally, the `ban_created` field is repositioned to come before `banned_until`. (#21602)

- The `setban` RPC can ban onion addresses again. This fixes a regression introduced in version 0.21.0. (#20852)

- The `getnodeaddresses` RPC now returns a "network" field indicating the
  network type (ipv4, ipv6, onion, or i2p) for each address.  (#21594)

- `getnodeaddresses` now also accepts a "network" argument (ipv4, ipv6, onion,
  or i2p) to return only addresses of the specified network.  (#21843)

- The `testmempoolaccept` RPC now accepts multiple transactions (still experimental at the moment,
  API may be unstable). This is intended for testing transaction packages with dependency
  relationships; it is not recommended for batch-validating independent transactions. In addition to
  mempool policy, package policies apply: the list cannot contain more than 25 transactions or have a
  total size exceeding 101K virtual bytes, and cannot conflict with (spend the same inputs as) each other or
  the mempool, even if it would be a valid BIP125 replace-by-fee. There are some known limitations to
  the accuracy of the test accept: it's possible for `testmempoolaccept` to return "allowed"=True for a
  group of transactions, but "too-long-mempool-chain" if they are actually submitted. (#20833)

- `addmultisigaddress` and `createmultisig` now support up to 20 keys for
  Segwit addresses. (#20867)

Changes to Wallet or GUI related RPCs can be found in the GUI or Wallet section below.

Build System
------------

- Release binaries are now produced using the new `guix`-based build system.
  The [/doc/release-process.md](/doc/release-process.md) document has been updated accordingly.

Files
-----

- The list of banned hosts and networks (via `setban` RPC) is now saved on disk
  in JSON format in `banlist.json` instead of `banlist.dat`. `banlist.dat` is
  only read on startup if `banlist.json` is not present. Changes are only written to the new
  `banlist.json`. A future version of DebitMyData PoW may completely ignore
  `banlist.dat`. (#20966)

New settings
------------

- The `-natpmp` option has been added to use NAT-PMP to map the listening port.
  If both UPnP and NAT-PMP are enabled, a successful allocation from UPnP
  prevails over one from NAT-PMP. (#18077)

Updated settings
----------------

Changes to Wallet or GUI related settings can be found in the GUI or Wallet section below.

- Passing an invalid `-rpcauth` argument now cause debitmydatad to fail to start.  (#20461)

Tools and Utilities
-------------------

- A new CLI `-addrinfo` command returns the number of addresses known to the
  node per network type (including Tor v2 versus v3) and total. This can be
  useful to see if the node knows enough addresses in a network to use options
  like `-onlynet=<network>` or to upgrade to this release of DebitMyData PoW 22.0
  that supports Tor v3 only.  (#21595)

- A new `-rpcwaittimeout` argument to `debitmydata-cli` sets the timeout
  in seconds to use with `-rpcwait`. If the timeout expires,
  `debitmydata-cli` will report a failure. (#21056)

Wallet
------

- External signers such as hardware wallets can now be used through the new RPC methods `enumeratesigners` and `displayaddress`. Support is also added to the `send` RPC call. This feature is experimental. See [external-signer.md](https://github.com/debitmydata/debitmydata/blob/22.x/doc/external-signer.md) for details. (#16546)

- A new `listdescriptors` RPC is available to inspect the contents of descriptor-enabled wallets.
  The RPC returns public versions of all imported descriptors, including their timestamp and flags.
  For ranged descriptors, it also returns the range boundaries and the next index to generate addresses from. (#20226)

- The `bumpfee` RPC is not available with wallets that have private keys
  disabled. `psbtbumpfee` can be used instead. (#20891)

- The `fundrawtransaction`, `send` and `walletcreatefundedpsbt` RPCs now support an `include_unsafe` option
  that when `true` allows using unsafe inputs to fund the transaction.
  Note that the resulting transaction may become invalid if one of the unsafe inputs disappears.
  If that happens, the transaction must be funded with different inputs and republished. (#21359)

- We now support up to 20 keys in `multi()` and `sortedmulti()` descriptors
  under `wsh()`. (#20867)

- Taproot descriptors can be imported into the wallet only after activation has occurred on the network (e.g. mainnet, testnet, signet) in use. See [descriptors.md](https://github.com/debitmydata/debitmydata/blob/22.x/doc/descriptors.md) for supported descriptors.

GUI changes
-----------

- External signers such as hardware wallets can now be used. These require an external tool such as [HWI](https://github.com/debitmydata-core/HWI) to be installed and configured under Options -> Wallet. When creating a new wallet a new option "External signer" will appear in the dialog. If the device is detected, its name is suggested as the wallet name. The watch-only keys are then automatically imported. Receive addresses can be verified on the device. The send dialog will automatically use the connected device. This feature is experimental and the UI may freeze for a few seconds when performing these actions.

Low-level changes
=================

RPC
---

- The RPC server can process a limited number of simultaneous RPC requests.
  Previously, if this limit was exceeded, the RPC server would respond with
  [status code 500 (`HTTP_INTERNAL_SERVER_ERROR`)](https://en.wikipedia.org/wiki/List_of_HTTP_status_codes#5xx_server_errors).
  Now it returns status code 503 (`HTTP_SERVICE_UNAVAILABLE`). (#18335)

- Error codes have been updated to be more accurate for the following error cases (#18466):
  - `signmessage` now returns RPC_INVALID_ADDRESS_OR_KEY (-5) if the
    passed address is invalid. Previously returned RPC_TYPE_ERROR (-3).
  - `verifymessage` now returns RPC_INVALID_ADDRESS_OR_KEY (-5) if the
    passed address is invalid. Previously returned RPC_TYPE_ERROR (-3).
  - `verifymessage` now returns RPC_TYPE_ERROR (-3) if the passed signature
    is malformed. Previously returned RPC_INVALID_ADDRESS_OR_KEY (-5).

Tests
-----

22.0 change log
===============

A detailed list of changes in this version follows. To keep the list to a manageable length, small refactors and typo fixes are not included, and similar changes are sometimes condensed into one line.

### Consensus
- debitmydata/debitmydata#19438 Introduce deploymentstatus (ajtowns)
- debitmydata/debitmydata#20207 Follow-up extra comments on taproot code and tests (sipa)
- debitmydata/debitmydata#21330 Deal with missing data in signature hashes more consistently (sipa)

### Policy
- debitmydata/debitmydata#18766 Disable fee estimation in blocksonly mode (by removing the fee estimates global) (darosior)
- debitmydata/debitmydata#20497 Add `MAX_STANDARD_SCRIPTSIG_SIZE` to policy (sanket1729)
- debitmydata/debitmydata#20611 Move `TX_MAX_STANDARD_VERSION` to policy (MarcoFalke)

### Mining
- debitmydata/debitmydata#19937, debitmydata/debitmydata#20923 Signet mining utility (ajtowns)

### Block and transaction handling
- debitmydata/debitmydata#14501 Fix possible data race when committing block files (luke-jr)
- debitmydata/debitmydata#15946 Allow maintaining the blockfilterindex when using prune (jonasschnelli)
- debitmydata/debitmydata#18710 Add local thread pool to CCheckQueue (hebasto)
- debitmydata/debitmydata#19521 Coinstats Index (fjahr)
- debitmydata/debitmydata#19806 UTXO snapshot activation (jamesob)
- debitmydata/debitmydata#19905 Remove dead CheckForkWarningConditionsOnNewFork (MarcoFalke)
- debitmydata/debitmydata#19935 Move SaltedHashers to separate file and add some new ones (achow101)
- debitmydata/debitmydata#20054 Remove confusing and useless "unexpected version" warning (MarcoFalke)
- debitmydata/debitmydata#20519 Handle rename failure in `DumpMempool(…)` by using the `RenameOver(…)` return value (practicalswift)
- debitmydata/debitmydata#20749, debitmydata/debitmydata#20750, debitmydata/debitmydata#21055, debitmydata/debitmydata#21270, debitmydata/debitmydata#21525, debitmydata/debitmydata#21391, debitmydata/debitmydata#21767, debitmydata/debitmydata#21866 Prune `g_chainman` usage (dongcarl)
- debitmydata/debitmydata#20833 rpc/validation: enable packages through testmempoolaccept (glozow)
- debitmydata/debitmydata#20834 Locks and docs in ATMP and CheckInputsFromMempoolAndCache (glozow)
- debitmydata/debitmydata#20854 Remove unnecessary try-block (amitiuttarwar)
- debitmydata/debitmydata#20868 Remove redundant check on pindex (jarolrod)
- debitmydata/debitmydata#20921 Don't try to invalidate genesis block in CChainState::InvalidateBlock (theStack)
- debitmydata/debitmydata#20972 Locks: Annotate CTxMemPool::check to require `cs_main` (dongcarl)
- debitmydata/debitmydata#21009 Remove RewindBlockIndex logic (dhruv)
- debitmydata/debitmydata#21025 Guard chainman chainstates with `cs_main` (dongcarl)
- debitmydata/debitmydata#21202 Two small clang lock annotation improvements (amitiuttarwar)
- debitmydata/debitmydata#21523 Run VerifyDB on all chainstates (jamesob)
- debitmydata/debitmydata#21573 Update libsecp256k1 subtree to latest master (sipa)
- debitmydata/debitmydata#21582, debitmydata/debitmydata#21584, debitmydata/debitmydata#21585 Fix assumeutxo crashes (MarcoFalke)
- debitmydata/debitmydata#21681 Fix ActivateSnapshot to use hardcoded nChainTx (jamesob)
- debitmydata/debitmydata#21796 index: Avoid async shutdown on init error (MarcoFalke)
- debitmydata/debitmydata#21946 Document and test lack of inherited signaling in RBF policy (ariard)
- debitmydata/debitmydata#22084 Package testmempoolaccept followups (glozow)
- debitmydata/debitmydata#22102 Remove `Warning:` from warning message printed for unknown new rules (prayank23)
- debitmydata/debitmydata#22112 Force port 0 in I2P (vasild)
- debitmydata/debitmydata#22135 CRegTestParams: Use `args` instead of `gArgs` (kiminuo)
- debitmydata/debitmydata#22146 Reject invalid coin height and output index when loading assumeutxo (MarcoFalke)
- debitmydata/debitmydata#22253 Distinguish between same tx and same-nonwitness-data tx in mempool (glozow)
- debitmydata/debitmydata#22261 Two small fixes to node broadcast logic (jnewbery)
- debitmydata/debitmydata#22415 Make `m_mempool` optional in CChainState (jamesob)
- debitmydata/debitmydata#22499 Update assumed chain params (sriramdvt)
- debitmydata/debitmydata#22589 net, doc: update I2P hardcoded seeds and docs for 22.0 (jonatack)

### P2P protocol and network code
- debitmydata/debitmydata#18077 Add NAT-PMP port forwarding support (hebasto)
- debitmydata/debitmydata#18722 addrman: improve performance by using more suitable containers (vasild)
- debitmydata/debitmydata#18819 Replace `cs_feeFilter` with simple std::atomic (MarcoFalke)
- debitmydata/debitmydata#19203 Add regression fuzz harness for CVE-2017-18350. Add FuzzedSocket (practicalswift)
- debitmydata/debitmydata#19288 fuzz: Add fuzzing harness for TorController (practicalswift)
- debitmydata/debitmydata#19415 Make DNS lookup mockable, add fuzzing harness (practicalswift)
- debitmydata/debitmydata#19509 Per-Peer Message Capture (troygiorshev)
- debitmydata/debitmydata#19763 Don't try to relay to the address' originator (vasild)
- debitmydata/debitmydata#19771 Replace enum CConnMan::NumConnections with enum class ConnectionDirection (luke-jr)
- debitmydata/debitmydata#19776 net, rpc: expose high bandwidth mode state via getpeerinfo (theStack)
- debitmydata/debitmydata#19832 Put disconnecting logs into BCLog::NET category (hebasto)
- debitmydata/debitmydata#19858 Periodically make block-relay connections and sync headers (sdaftuar)
- debitmydata/debitmydata#19884 No delay in adding fixed seeds if -dnsseed=0 and peers.dat is empty (dhruv)
- debitmydata/debitmydata#20079 Treat handshake misbehavior like unknown message (MarcoFalke)
- debitmydata/debitmydata#20138 Assume that SetCommonVersion is called at most once per peer (MarcoFalke)
- debitmydata/debitmydata#20162 p2p: declare Announcement::m_state as uint8_t, add getter/setter (jonatack)
- debitmydata/debitmydata#20197 Protect onions in AttemptToEvictConnection(), add eviction protection test coverage (jonatack)
- debitmydata/debitmydata#20210 assert `CNode::m_inbound_onion` is inbound in ctor, add getter, unit tests (jonatack)
- debitmydata/debitmydata#20228 addrman: Make addrman a top-level component (jnewbery)
- debitmydata/debitmydata#20234 Don't bind on 0.0.0.0 if binds are restricted to Tor (vasild)
- debitmydata/debitmydata#20477 Add unit testing of node eviction logic (practicalswift)
- debitmydata/debitmydata#20516 Well-defined CAddress disk serialization, and addrv2 anchors.dat (sipa)
- debitmydata/debitmydata#20557 addrman: Fix new table bucketing during unserialization (jnewbery)
- debitmydata/debitmydata#20561 Periodically clear `m_addr_known` (sdaftuar)
- debitmydata/debitmydata#20599 net processing: Tolerate sendheaders and sendcmpct messages before verack (jnewbery)
- debitmydata/debitmydata#20616 Check CJDNS address is valid (lontivero)
- debitmydata/debitmydata#20617 Remove `m_is_manual_connection` from CNodeState (ariard)
- debitmydata/debitmydata#20624 net processing: Remove nStartingHeight check from block relay (jnewbery)
- debitmydata/debitmydata#20651 Make p2p recv buffer timeout 20 minutes for all peers (jnewbery)
- debitmydata/debitmydata#20661 Only select from addrv2-capable peers for torv3 address relay (sipa)
- debitmydata/debitmydata#20685 Add I2P support using I2P SAM (vasild)
- debitmydata/debitmydata#20690 Clean up logging of outbound connection type (sdaftuar)
- debitmydata/debitmydata#20721 Move ping data to `net_processing` (jnewbery)
- debitmydata/debitmydata#20724 Cleanup of -debug=net log messages (ajtowns)
- debitmydata/debitmydata#20747 net processing: Remove dropmessagestest (jnewbery)
- debitmydata/debitmydata#20764 cli -netinfo peer connections dashboard updates 🎄 ✨ (jonatack)
- debitmydata/debitmydata#20788 add RAII socket and use it instead of bare SOCKET (vasild)
- debitmydata/debitmydata#20791 remove unused legacyWhitelisted in AcceptConnection() (jonatack)
- debitmydata/debitmydata#20816 Move RecordBytesSent() call out of `cs_vSend` lock (jnewbery)
- debitmydata/debitmydata#20845 Log to net debug in MaybeDiscourageAndDisconnect except for noban and manual peers (MarcoFalke)
- debitmydata/debitmydata#20864 Move SocketSendData lock annotation to header (MarcoFalke)
- debitmydata/debitmydata#20965 net, rpc:  return `NET_UNROUTABLE` as `not_publicly_routable`, automate helps (jonatack)
- debitmydata/debitmydata#20966 banman: save the banlist in a JSON format on disk (vasild)
- debitmydata/debitmydata#21015 Make all of `net_processing` (and some of net) use std::chrono types (dhruv)
- debitmydata/debitmydata#21029 debitmydata-cli: Correct docs (no "generatenewaddress" exists) (luke-jr)
- debitmydata/debitmydata#21148 Split orphan handling from `net_processing` into txorphanage (ajtowns)
- debitmydata/debitmydata#21162 Net Processing: Move RelayTransaction() into PeerManager (jnewbery)
- debitmydata/debitmydata#21167 make `CNode::m_inbound_onion` public, initialize explicitly (jonatack)
- debitmydata/debitmydata#21186 net/net processing: Move addr data into `net_processing` (jnewbery)
- debitmydata/debitmydata#21187 Net processing: Only call PushAddress() from `net_processing` (jnewbery)
- debitmydata/debitmydata#21198 Address outstanding review comments from PR20721 (jnewbery)
- debitmydata/debitmydata#21222 log: Clarify log message when file does not exist (MarcoFalke)
- debitmydata/debitmydata#21235 Clarify disconnect log message in ProcessGetBlockData, remove send bool (MarcoFalke)
- debitmydata/debitmydata#21236 Net processing: Extract `addr` send functionality into MaybeSendAddr() (jnewbery)
- debitmydata/debitmydata#21261 update inbound eviction protection for multiple networks, add I2P peers (jonatack)
- debitmydata/debitmydata#21328 net, refactor: pass uint16 CService::port as uint16 (jonatack)
- debitmydata/debitmydata#21387 Refactor sock to add I2P fuzz and unit tests (vasild)
- debitmydata/debitmydata#21395 Net processing: Remove unused CNodeState.address member (jnewbery)
- debitmydata/debitmydata#21407 i2p: limit the size of incoming messages (vasild)
- debitmydata/debitmydata#21506 p2p, refactor: make NetPermissionFlags an enum class (jonatack)
- debitmydata/debitmydata#21509 Don't send FEEFILTER in blocksonly mode (mzumsande)
- debitmydata/debitmydata#21560 Add Tor v3 hardcoded seeds (laanwj)
- debitmydata/debitmydata#21563 Restrict period when `cs_vNodes` mutex is locked (hebasto)
- debitmydata/debitmydata#21564 Avoid calling getnameinfo when formatting IPv4 addresses in CNetAddr::ToStringIP (practicalswift)
- debitmydata/debitmydata#21631 i2p: always check the return value of Sock::Wait() (vasild)
- debitmydata/debitmydata#21644 p2p, bugfix: use NetPermissions::HasFlag() in CConnman::Bind() (jonatack)
- debitmydata/debitmydata#21659 flag relevant Sock methods with [[nodiscard]] (vasild)
- debitmydata/debitmydata#21750 remove unnecessary check of `CNode::cs_vSend` (vasild)
- debitmydata/debitmydata#21756 Avoid calling `getnameinfo` when formatting IPv6 addresses in `CNetAddr::ToStringIP` (practicalswift)
- debitmydata/debitmydata#21775 Limit `m_block_inv_mutex` (MarcoFalke)
- debitmydata/debitmydata#21825 Add I2P hardcoded seeds (jonatack)
- debitmydata/debitmydata#21843 p2p, rpc: enable GetAddr, GetAddresses, and getnodeaddresses by network (jonatack)
- debitmydata/debitmydata#21845 net processing: Don't require locking `cs_main` before calling RelayTransactions() (jnewbery)
- debitmydata/debitmydata#21872 Sanitize message type for logging (laanwj)
- debitmydata/debitmydata#21914 Use stronger AddLocal() for our I2P address (vasild)
- debitmydata/debitmydata#21985 Return IPv6 scope id in `CNetAddr::ToStringIP()` (laanwj)
- debitmydata/debitmydata#21992 Remove -feefilter option (amadeuszpawlik)
- debitmydata/debitmydata#21996 Pass strings to NetPermissions::TryParse functions by const ref (jonatack)
- debitmydata/debitmydata#22013 ignore block-relay-only peers when skipping DNS seed (ajtowns)
- debitmydata/debitmydata#22050 Remove tor v2 support (jonatack)
- debitmydata/debitmydata#22096 AddrFetch - don't disconnect on self-announcements (mzumsande)
- debitmydata/debitmydata#22141 net processing: Remove hash and fValidatedHeaders from QueuedBlock (jnewbery)
- debitmydata/debitmydata#22144 Randomize message processing peer order (sipa)
- debitmydata/debitmydata#22147 Protect last outbound HB compact block peer (sdaftuar)
- debitmydata/debitmydata#22179 Torv2 removal followups (vasild)
- debitmydata/debitmydata#22211 Relay I2P addresses even if not reachable (by us) (vasild)
- debitmydata/debitmydata#22284 Performance improvements to ProtectEvictionCandidatesByRatio() (jonatack)
- debitmydata/debitmydata#22387 Rate limit the processing of rumoured addresses (sipa)
- debitmydata/debitmydata#22455 addrman: detect on-disk corrupted nNew and nTried during unserialization (vasild)

### Wallet
- debitmydata/debitmydata#15710 Catch `ios_base::failure` specifically (Bushstar)
- debitmydata/debitmydata#16546 External signer support - Wallet Box edition (Sjors)
- debitmydata/debitmydata#17331 Use effective values throughout coin selection (achow101)
- debitmydata/debitmydata#18418 Increase `OUTPUT_GROUP_MAX_ENTRIES` to 100 (fjahr)
- debitmydata/debitmydata#18842 Mark replaced tx to not be in the mempool anymore (MarcoFalke)
- debitmydata/debitmydata#19136 Add `parent_desc` to `getaddressinfo` (achow101)
- debitmydata/debitmydata#19137 wallettool: Add dump and createfromdump commands (achow101)
- debitmydata/debitmydata#19651 `importdescriptor`s update existing (S3RK)
- debitmydata/debitmydata#20040 Refactor OutputGroups to handle fees and spending eligibility on grouping (achow101)
- debitmydata/debitmydata#20202 Make BDB support optional (achow101)
- debitmydata/debitmydata#20226, debitmydata/debitmydata#21277, - debitmydata/debitmydata#21063 Add `listdescriptors` command (S3RK)
- debitmydata/debitmydata#20267 Disable and fix tests for when BDB is not compiled (achow101)
- debitmydata/debitmydata#20275 List all wallets in non-SQLite and non-BDB builds (ryanofsky)
- debitmydata/debitmydata#20365 wallettool: Add parameter to create descriptors wallet (S3RK)
- debitmydata/debitmydata#20403 `upgradewallet` fixes, improvements, test coverage (jonatack)
- debitmydata/debitmydata#20448 `unloadwallet`: Allow specifying `wallet_name` param matching RPC endpoint wallet (luke-jr)
- debitmydata/debitmydata#20536 Error with "Transaction too large" if the funded tx will end up being too large after signing (achow101)
- debitmydata/debitmydata#20687 Add missing check for -descriptors wallet tool option (MarcoFalke)
- debitmydata/debitmydata#20952 Add BerkeleyDB version sanity check at init time (laanwj)
- debitmydata/debitmydata#21127 Load flags before everything else (Sjors)
- debitmydata/debitmydata#21141 Add new format string placeholders for walletnotify (maayank)
- debitmydata/debitmydata#21238 A few descriptor improvements to prepare for Taproot support (sipa)
- debitmydata/debitmydata#21302 `createwallet` examples for descriptor wallets (S3RK)
- debitmydata/debitmydata#21329 descriptor wallet: Cache last hardened xpub and use in normalized descriptors (achow101)
- debitmydata/debitmydata#21365 Basic Taproot signing support for descriptor wallets (sipa)
- debitmydata/debitmydata#21417 Misc external signer improvement and HWI 2 support (Sjors)
- debitmydata/debitmydata#21467 Move external signer out of wallet module (Sjors)
- debitmydata/debitmydata#21572 Fix wrong wallet RPC context set after #21366 (ryanofsky)
- debitmydata/debitmydata#21574 Drop JSONRPCRequest constructors after #21366 (ryanofsky)
- debitmydata/debitmydata#21666 Miscellaneous external signer changes (fanquake)
- debitmydata/debitmydata#21759 Document coin selection code (glozow)
- debitmydata/debitmydata#21786 Ensure sat/vB feerates are in range (mantissa of 3) (jonatack)
- debitmydata/debitmydata#21944 Fix issues when `walletdir` is root directory (prayank23)
- debitmydata/debitmydata#22042 Replace size/weight estimate tuple with struct for named fields (instagibbs)
- debitmydata/debitmydata#22051 Basic Taproot derivation support for descriptors (sipa)
- debitmydata/debitmydata#22154 Add OutputType::BECH32M and related wallet support for fetching bech32m addresses (achow101)
- debitmydata/debitmydata#22156 Allow tr() import only when Taproot is active (achow101)
- debitmydata/debitmydata#22166 Add support for inferring tr() descriptors (sipa)
- debitmydata/debitmydata#22173 Do not load external signers wallets when unsupported (achow101)
- debitmydata/debitmydata#22308 Add missing BlockUntilSyncedToCurrentChain (MarcoFalke)
- debitmydata/debitmydata#22334 Do not spam about non-existent spk managers (S3RK)
- debitmydata/debitmydata#22379 Erase spkmans rather than setting to nullptr (achow101)
- debitmydata/debitmydata#22421 Make IsSegWitOutput return true for taproot outputs (sipa)
- debitmydata/debitmydata#22461 Change ScriptPubKeyMan::Upgrade default to True (achow101)
- debitmydata/debitmydata#22492 Reorder locks in dumpwallet to avoid lock order assertion (achow101)
- debitmydata/debitmydata#22686 Use GetSelectionAmount in ApproximateBestSubset (achow101)

### RPC and other APIs
- debitmydata/debitmydata#18335, debitmydata/debitmydata#21484 cli: Print useful error if debitmydatad rpc work queue exceeded (LarryRuane)
- debitmydata/debitmydata#18466 Fix invalid parameter error codes for `{sign,verify}message` RPCs (theStack)
- debitmydata/debitmydata#18772 Calculate fees in `getblock` using BlockUndo data (robot-visions)
- debitmydata/debitmydata#19033 http: Release work queue after event base finish (promag)
- debitmydata/debitmydata#19055 Add MuHash3072 implementation (fjahr)
- debitmydata/debitmydata#19145 Add `hash_type` MUHASH for gettxoutsetinfo (fjahr)
- debitmydata/debitmydata#19847 Avoid duplicate set lookup in `gettxoutproof` (promag)
- debitmydata/debitmydata#20286 Deprecate `addresses` and `reqSigs` from RPC outputs (mjdietzx)
- debitmydata/debitmydata#20459 Fail to return undocumented return values (MarcoFalke)
- debitmydata/debitmydata#20461 Validate `-rpcauth` arguments (promag)
- debitmydata/debitmydata#20556 Properly document return values (`submitblock`, `gettxout`, `getblocktemplate`, `scantxoutset`) (MarcoFalke)
- debitmydata/debitmydata#20755 Remove deprecated fields from `getpeerinfo` (amitiuttarwar)
- debitmydata/debitmydata#20832 Better error messages for invalid addresses (eilx2)
- debitmydata/debitmydata#20867 Support up to 20 keys for multisig under Segwit context (darosior)
- debitmydata/debitmydata#20877 cli: `-netinfo` user help and argument parsing improvements (jonatack)
- debitmydata/debitmydata#20891 Remove deprecated bumpfee behavior (achow101)
- debitmydata/debitmydata#20916 Return wtxid from `testmempoolaccept` (MarcoFalke)
- debitmydata/debitmydata#20917 Add missing signet mentions in network name lists (theStack)
- debitmydata/debitmydata#20941 Document `RPC_TRANSACTION_ALREADY_IN_CHAIN` exception (jarolrod)
- debitmydata/debitmydata#20944 Return total fee in `getmempoolinfo` (MarcoFalke)
- debitmydata/debitmydata#20964 Add specific error code for "wallet already loaded" (laanwj)
- debitmydata/debitmydata#21053 Document {previous,next}blockhash as optional (theStack)
- debitmydata/debitmydata#21056 Add a `-rpcwaittimeout` parameter to limit time spent waiting (cdecker)
- debitmydata/debitmydata#21192 cli: Treat high detail levels as maximum in `-netinfo` (laanwj)
- debitmydata/debitmydata#21311 Document optional fields for `getchaintxstats` result (theStack)
- debitmydata/debitmydata#21359 `include_unsafe` option for fundrawtransaction (t-bast)
- debitmydata/debitmydata#21426 Remove `scantxoutset` EXPERIMENTAL warning (jonatack)
- debitmydata/debitmydata#21544 Missing doc updates for bumpfee psbt update (MarcoFalke)
- debitmydata/debitmydata#21594 Add `network` field to `getnodeaddresses` (jonatack)
- debitmydata/debitmydata#21595, debitmydata/debitmydata#21753 cli: Create `-addrinfo` (jonatack)
- debitmydata/debitmydata#21602 Add additional ban time fields to `listbanned` (jarolrod)
- debitmydata/debitmydata#21679 Keep default argument value in correct type (promag)
- debitmydata/debitmydata#21718 Improve error message for `getblock` invalid datatype (klementtan)
- debitmydata/debitmydata#21913 RPCHelpMan fixes (kallewoof)
- debitmydata/debitmydata#22021 `bumpfee`/`psbtbumpfee` fixes and updates (jonatack)
- debitmydata/debitmydata#22043 `addpeeraddress` test coverage, code simplify/constness (jonatack)
- debitmydata/debitmydata#22327 cli: Avoid truncating `-rpcwaittimeout` (MarcoFalke)

### GUI
- debitmydata/debitmydata#18948 Call setParent() in the parent's context (hebasto)
- debitmydata/debitmydata#20482 Add depends qt fix for ARM macs (jonasschnelli)
- debitmydata/debitmydata#21836 scripted-diff: Replace three dots with ellipsis in the ui strings (hebasto)
- debitmydata/debitmydata#21935 Enable external signer support for GUI builds (Sjors)
- debitmydata/debitmydata#22133 Make QWindowsVistaStylePlugin available again (regression) (hebasto)
- debitmydata-core/gui#4 UI external signer support (e.g. hardware wallet) (Sjors)
- debitmydata-core/gui#13 Hide peer detail view if multiple are selected (promag)
- debitmydata-core/gui#18 Add peertablesortproxy module (hebasto)
- debitmydata-core/gui#21 Improve pruning tooltip (fluffypony, DebitMyDataErrorLog)
- debitmydata-core/gui#72 Log static plugins meta data and used style (hebasto)
- debitmydata-core/gui#79 Embed monospaced font (hebasto)
- debitmydata-core/gui#85 Remove unused "What's This" button in dialogs on Windows OS (hebasto)
- debitmydata-core/gui#115 Replace "Hide tray icon" option with positive "Show tray icon" one (hebasto)
- debitmydata-core/gui#118 Remove BDB version from the Information tab (hebasto)
- debitmydata-core/gui#121 Early subscribe core signals in transaction table model (promag)
- debitmydata-core/gui#123 Do not accept command while executing another one (hebasto)
- debitmydata-core/gui#125 Enable changing the autoprune block space size in intro dialog (luke-jr)
- debitmydata-core/gui#138 Unlock encrypted wallet "OK" button bugfix (mjdietzx)
- debitmydata-core/gui#139 doc: Improve gui/src/qt README.md (jarolrod)
- debitmydata-core/gui#154 Support macOS Dark mode (goums, Uplab)
- debitmydata-core/gui#162 Add network to peers window and peer details (jonatack)
- debitmydata-core/gui#163, debitmydata-core/gui#180 Peer details: replace Direction with Connection Type (jonatack)
- debitmydata-core/gui#164 Handle peer addition/removal in a right way (hebasto)
- debitmydata-core/gui#165 Save QSplitter state in QSettings (hebasto)
- debitmydata-core/gui#173 Follow Qt docs when implementing rowCount and columnCount (hebasto)
- debitmydata-core/gui#179 Add Type column to peers window, update peer details name/tooltip (jonatack)
- debitmydata-core/gui#186 Add information to "Confirm fee bump" window (prayank23)
- debitmydata-core/gui#189 Drop workaround for QTBUG-42503 which was fixed in Qt 5.5.0 (prusnak)
- debitmydata-core/gui#194 Save/restore RPCConsole geometry only for window (hebasto)
- debitmydata-core/gui#202 Fix right panel toggle in peers tab (RandyMcMillan)
- debitmydata-core/gui#203 Display plain "Inbound" in peer details (jonatack)
- debitmydata-core/gui#204 Drop buggy TableViewLastColumnResizingFixer class (hebasto)
- debitmydata-core/gui#205, debitmydata-core/gui#229 Save/restore TransactionView and recentRequestsView tables column sizes (hebasto)
- debitmydata-core/gui#206 Display fRelayTxes and `bip152_highbandwidth_{to, from}` in peer details (jonatack)
- debitmydata-core/gui#213 Add Copy Address Action to Payment Requests (jarolrod)
- debitmydata-core/gui#214 Disable requests context menu actions when appropriate (jarolrod)
- debitmydata-core/gui#217 Make warning label look clickable (jarolrod)
- debitmydata-core/gui#219 Prevent the main window popup menu (hebasto)
- debitmydata-core/gui#220 Do not translate file extensions (hebasto)
- debitmydata-core/gui#221 RPCConsole translatable string fixes and improvements (jonatack)
- debitmydata-core/gui#226 Add "Last Block" and "Last Tx" rows to peer details area (jonatack)
- debitmydata-core/gui#233 qt test: Don't bind to regtest port (achow101)
- debitmydata-core/gui#243 Fix issue when disabling the auto-enabled blank wallet checkbox (jarolrod)
- debitmydata-core/gui#246 Revert "qt: Use "fusion" style on macOS Big Sur with old Qt" (hebasto)
- debitmydata-core/gui#248 For values of "Bytes transferred" and "Bytes/s" with 1000-based prefix names use 1000-based divisor instead of 1024-based (wodry)
- debitmydata-core/gui#251 Improve URI/file handling message (hebasto)
- debitmydata-core/gui#256 Save/restore column sizes of the tables in the Peers tab (hebasto)
- debitmydata-core/gui#260 Handle exceptions isntead of crash (hebasto)
- debitmydata-core/gui#263 Revamp context menus (hebasto)
- debitmydata-core/gui#271 Don't clear console prompt when font resizing (jarolrod)
- debitmydata-core/gui#275 Support runtime appearance adjustment on macOS (hebasto)
- debitmydata-core/gui#276 Elide long strings in their middle in the Peers tab (hebasto)
- debitmydata-core/gui#281 Set shortcuts for console's resize buttons (jarolrod)
- debitmydata-core/gui#293 Enable wordWrap for Services (RandyMcMillan)
- debitmydata-core/gui#296 Do not use QObject::tr plural syntax for numbers with a unit symbol (hebasto)
- debitmydata-core/gui#297 Avoid unnecessary translations (hebasto)
- debitmydata-core/gui#298 Peertableview alternating row colors (RandyMcMillan)
- debitmydata-core/gui#300 Remove progress bar on modal overlay (brunoerg)
- debitmydata-core/gui#309 Add access to the Peers tab from the network icon (hebasto)
- debitmydata-core/gui#311 Peers Window rename 'Peer id' to 'Peer' (jarolrod)
- debitmydata-core/gui#313 Optimize string concatenation by default (hebasto)
- debitmydata-core/gui#325 Align numbers in the "Peer Id" column to the right (hebasto)
- debitmydata-core/gui#329 Make console buttons look clickable (jarolrod)
- debitmydata-core/gui#330 Allow prompt icon to be colorized (jarolrod)
- debitmydata-core/gui#331 Make RPC console welcome message translation-friendly (hebasto)
- debitmydata-core/gui#332 Replace disambiguation strings with translator comments (hebasto)
- debitmydata-core/gui#335 test: Use QSignalSpy instead of QEventLoop (jarolrod)
- debitmydata-core/gui#343 Improve the GUI responsiveness when progress dialogs are used (hebasto)
- debitmydata-core/gui#361 Fix GUI segfault caused by debitmydata/debitmydata#22216 (ryanofsky)
- debitmydata-core/gui#362 Add keyboard shortcuts to context menus (luke-jr)
- debitmydata-core/gui#366 Dark Mode fixes/portability (luke-jr)
- debitmydata-core/gui#375 Emit dataChanged signal to dynamically re-sort Peers table (hebasto)
- debitmydata-core/gui#393 Fix regression in "Encrypt Wallet" menu item (hebasto)
- debitmydata-core/gui#396 Ensure external signer option remains disabled without signers (achow101)
- debitmydata-core/gui#406 Handle new added plurals in `debitmydata_en.ts` (hebasto)

### Build system
- debitmydata/debitmydata#17227 Add Android packaging support (icota)
- debitmydata/debitmydata#17920 guix: Build support for macOS (dongcarl)
- debitmydata/debitmydata#18298 Fix Qt processing of configure script for depends with DEBUG=1 (hebasto)
- debitmydata/debitmydata#19160 multiprocess: Add basic spawn and IPC support (ryanofsky)
- debitmydata/debitmydata#19504 Bump minimum python version to 3.6 (ajtowns)
- debitmydata/debitmydata#19522 fix building libconsensus with reduced exports for Darwin targets (fanquake)
- debitmydata/debitmydata#19683 Pin clang search paths for darwin host (dongcarl)
- debitmydata/debitmydata#19764 Split boost into build/host packages + bump + cleanup (dongcarl)
- debitmydata/debitmydata#19817 libtapi 1100.0.11 (fanquake)
- debitmydata/debitmydata#19846 enable unused member function diagnostic (Zero-1729)
- debitmydata/debitmydata#19867 Document and cleanup Qt hacks (fanquake)
- debitmydata/debitmydata#20046 Set `CMAKE_INSTALL_RPATH` for native packages (ryanofsky)
- debitmydata/debitmydata#20223 Drop the leading 0 from the version number (achow101)
- debitmydata/debitmydata#20333 Remove `native_biplist` dependency (fanquake)
- debitmydata/debitmydata#20353 configure: Support -fdebug-prefix-map and -fmacro-prefix-map (ajtowns)
- debitmydata/debitmydata#20359 Various config.site.in improvements and linting (dongcarl)
- debitmydata/debitmydata#20413 Require C++17 compiler (MarcoFalke)
- debitmydata/debitmydata#20419 Set minimum supported macOS to 10.14 (fanquake)
- debitmydata/debitmydata#20421 miniupnpc 2.2.2 (fanquake)
- debitmydata/debitmydata#20422 Mac deployment unification (fanquake)
- debitmydata/debitmydata#20424 Update univalue subtree (MarcoFalke)
- debitmydata/debitmydata#20449 Fix Windows installer build (achow101)
- debitmydata/debitmydata#20468 Warn when generating man pages for binaries built from a dirty branch (tylerchambers)
- debitmydata/debitmydata#20469 Avoid secp256k1.h include from system (dergoegge)
- debitmydata/debitmydata#20470 Replace genisoimage with xorriso (dongcarl)
- debitmydata/debitmydata#20471 Use C++17 in depends (fanquake)
- debitmydata/debitmydata#20496 Drop unneeded macOS framework dependencies (hebasto)
- debitmydata/debitmydata#20520 Do not force Precompiled Headers (PCH) for building Qt on Linux (hebasto)
- debitmydata/debitmydata#20549 Support make src/debitmydata-node and src/debitmydata-gui (promag)
- debitmydata/debitmydata#20565 Ensure PIC build for bdb on Android (BlockMechanic)
- debitmydata/debitmydata#20594 Fix getauxval calls in randomenv.cpp (jonasschnelli)
- debitmydata/debitmydata#20603 Update crc32c subtree (MarcoFalke)
- debitmydata/debitmydata#20609 configure: output notice that test binary is disabled by fuzzing (apoelstra)
- debitmydata/debitmydata#20619 guix: Quality of life improvements (dongcarl)
- debitmydata/debitmydata#20629 Improve id string robustness (dongcarl)
- debitmydata/debitmydata#20641 Use Qt top-level build facilities (hebasto)
- debitmydata/debitmydata#20650 Drop workaround for a fixed bug in Qt build system (hebasto)
- debitmydata/debitmydata#20673 Use more legible qmake commands in qt package (hebasto)
- debitmydata/debitmydata#20684 Define .INTERMEDIATE target once only (hebasto)
- debitmydata/debitmydata#20720 more robustly check for fcf-protection support (fanquake)
- debitmydata/debitmydata#20734 Make platform-specific targets available for proper platform builds only (hebasto)
- debitmydata/debitmydata#20936 build fuzz tests by default (danben)
- debitmydata/debitmydata#20937 guix: Make nsis reproducible by respecting SOURCE-DATE-EPOCH (dongcarl)
- debitmydata/debitmydata#20938 fix linking against -latomic when building for riscv (fanquake)
- debitmydata/debitmydata#20939 fix `RELOC_SECTION` security check for debitmydata-util (fanquake)
- debitmydata/debitmydata#20963 gitian-linux: Build binaries for 64-bit POWER (continued) (laanwj)
- debitmydata/debitmydata#21036 gitian: Bump descriptors to focal for 22.0 (fanquake)
- debitmydata/debitmydata#21045 Adds switch to enable/disable randomized base address in MSVC builds (EthanHeilman)
- debitmydata/debitmydata#21065 make macOS HOST in download-osx generic (fanquake)
- debitmydata/debitmydata#21078 guix: only download sources for hosts being built (fanquake)
- debitmydata/debitmydata#21116 Disable --disable-fuzz-binary for gitian/guix builds (hebasto)
- debitmydata/debitmydata#21182 remove mostly pointless `BOOST_PROCESS` macro (fanquake)
- debitmydata/debitmydata#21205 actually fail when Boost is missing (fanquake)
- debitmydata/debitmydata#21209 use newer source for libnatpmp (fanquake)
- debitmydata/debitmydata#21226 Fix fuzz binary compilation under windows (danben)
- debitmydata/debitmydata#21231 Add /opt/homebrew to path to look for boost libraries (fyquah)
- debitmydata/debitmydata#21239 guix: Add codesignature attachment support for osx+win (dongcarl)
- debitmydata/debitmydata#21250 Make `HAVE_O_CLOEXEC` available outside LevelDB (bugfix) (theStack)
- debitmydata/debitmydata#21272 guix: Passthrough `SDK_PATH` into container (dongcarl)
- debitmydata/debitmydata#21274 assumptions:  Assume C++17 (fanquake)
- debitmydata/debitmydata#21286 Bump minimum Qt version to 5.9.5 (hebasto)
- debitmydata/debitmydata#21298 guix: Bump time-machine, glibc, and linux-headers (dongcarl)
- debitmydata/debitmydata#21304 guix: Add guix-clean script + establish gc-root for container profiles (dongcarl)
- debitmydata/debitmydata#21320 fix libnatpmp macos cross compile (fanquake)
- debitmydata/debitmydata#21321 guix: Add curl to required tool list (hebasto)
- debitmydata/debitmydata#21333 set Unicode true for NSIS installer (fanquake)
- debitmydata/debitmydata#21339 Make `AM_CONDITIONAL([ENABLE_EXTERNAL_SIGNER])` unconditional (hebasto)
- debitmydata/debitmydata#21349 Fix fuzz-cuckoocache cross-compiling with DEBUG=1 (hebasto)
- debitmydata/debitmydata#21354 build, doc: Drop no longer required packages from macOS cross-compiling dependencies (hebasto)
- debitmydata/debitmydata#21363 build, qt: Improve Qt static plugins/libs check code (hebasto)
- debitmydata/debitmydata#21375 guix: Misc feedback-based fixes + hier restructuring (dongcarl)
- debitmydata/debitmydata#21376 Qt 5.12.10 (fanquake)
- debitmydata/debitmydata#21382 Clean remnants of QTBUG-34748 fix (hebasto)
- debitmydata/debitmydata#21400 Fix regression introduced in #21363 (hebasto)
- debitmydata/debitmydata#21403 set --build when configuring packages in depends (fanquake)
- debitmydata/debitmydata#21421 don't try and use -fstack-clash-protection on Windows (fanquake)
- debitmydata/debitmydata#21423 Cleanups and follow ups after bumping Qt to 5.12.10 (hebasto)
- debitmydata/debitmydata#21427 Fix `id_string` invocations (dongcarl)
- debitmydata/debitmydata#21430 Add -Werror=implicit-fallthrough compile flag (hebasto)
- debitmydata/debitmydata#21457 Split libtapi and clang out of `native_cctools` (fanquake)
- debitmydata/debitmydata#21462 guix: Add guix-{attest,verify} scripts (dongcarl)
- debitmydata/debitmydata#21495 build, qt: Fix static builds on macOS Big Sur (hebasto)
- debitmydata/debitmydata#21497 Do not opt-in unused CoreWLAN stuff in depends for macOS (hebasto)
- debitmydata/debitmydata#21543 Enable safe warnings for msvc builds (hebasto)
- debitmydata/debitmydata#21565 Make `debitmydata_qt.m4` more generic (fanquake)
- debitmydata/debitmydata#21610 remove -Wdeprecated-register from NOWARN flags (fanquake)
- debitmydata/debitmydata#21613 enable -Wdocumentation (fanquake)
- debitmydata/debitmydata#21629 Fix configuring when building depends with `NO_BDB=1` (fanquake)
- debitmydata/debitmydata#21654 build, qt: Make Qt rcc output always deterministic (hebasto)
- debitmydata/debitmydata#21655 build, qt: No longer need to set `QT_RCC_TEST=1` for determinism (hebasto)
- debitmydata/debitmydata#21658 fix make deploy for arm64-darwin (sgulls)
- debitmydata/debitmydata#21694 Use XLIFF file to provide more context to Transifex translators (hebasto)
- debitmydata/debitmydata#21708, debitmydata/debitmydata#21593 Drop pointless sed commands (hebasto)
- debitmydata/debitmydata#21731 Update msvc build to use Qt5.12.10 binaries (sipsorcery)
- debitmydata/debitmydata#21733 Re-add command to install vcpkg (dplusplus1024)
- debitmydata/debitmydata#21793 Use `-isysroot` over `--sysroot` on macOS (fanquake)
- debitmydata/debitmydata#21869 Add missing `-D_LIBCPP_DEBUG=1` to debug flags (MarcoFalke)
- debitmydata/debitmydata#21889 macho: check for control flow instrumentation (fanquake)
- debitmydata/debitmydata#21920 Improve macro for testing -latomic requirement (MarcoFalke)
- debitmydata/debitmydata#21991 libevent 2.1.12-stable (fanquake)
- debitmydata/debitmydata#22054 Bump Qt version to 5.12.11 (hebasto)
- debitmydata/debitmydata#22063 Use Qt archive of the same version as the compiled binaries (hebasto)
- debitmydata/debitmydata#22070 Don't use cf-protection when targeting arm-apple-darwin (fanquake)
- debitmydata/debitmydata#22071 Latest config.guess and config.sub (fanquake)
- debitmydata/debitmydata#22075 guix: Misc leftover usability improvements (dongcarl)
- debitmydata/debitmydata#22123 Fix qt.mk for mac arm64 (promag)
- debitmydata/debitmydata#22174 build, qt: Fix libraries linking order for Linux hosts (hebasto)
- debitmydata/debitmydata#22182 guix: Overhaul how guix-{attest,verify} works and hierarchy (dongcarl)
- debitmydata/debitmydata#22186 build, qt: Fix compiling qt package in depends with GCC 11 (hebasto)
- debitmydata/debitmydata#22199 macdeploy: minor fixups and simplifications (fanquake)
- debitmydata/debitmydata#22230 Fix MSVC linker /SubSystem option for debitmydata-qt.exe (hebasto)
- debitmydata/debitmydata#22234 Mark print-% target as phony (dgoncharov)
- debitmydata/debitmydata#22238 improve detection of eBPF support (fanquake)
- debitmydata/debitmydata#22258 Disable deprecated-copy warning only when external warnings are enabled (MarcoFalke)
- debitmydata/debitmydata#22320 set minimum required Boost to 1.64.0 (fanquake)
- debitmydata/debitmydata#22348 Fix cross build for Windows with Boost Process (hebasto)
- debitmydata/debitmydata#22365 guix: Avoid relying on newer symbols by rebasing our cross toolchains on older glibcs (dongcarl)
- debitmydata/debitmydata#22381 guix: Test security-check sanity before performing them (with macOS) (fanquake)
- debitmydata/debitmydata#22405 Remove --enable-glibc-back-compat from Guix build (fanquake)
- debitmydata/debitmydata#22406 Remove --enable-determinism configure option (fanquake)
- debitmydata/debitmydata#22410 Avoid GCC 7.1 ABI change warning in guix build (sipa)
- debitmydata/debitmydata#22436 use aarch64 Clang if cross-compiling for darwin on aarch64 (fanquake)
- debitmydata/debitmydata#22465 guix: Pin kernel-header version, time-machine to upstream 1.3.0 commit (dongcarl)
- debitmydata/debitmydata#22511 guix: Silence `getent(1)` invocation, doc fixups (dongcarl)
- debitmydata/debitmydata#22531 guix: Fixes to guix-{attest,verify} (achow101)
- debitmydata/debitmydata#22642 release: Release with separate sha256sums and sig files (dongcarl)
- debitmydata/debitmydata#22685 clientversion: No suffix `#if CLIENT_VERSION_IS_RELEASE` (dongcarl)
- debitmydata/debitmydata#22713 Fix build with Boost 1.77.0 (sizeofvoid)

### Tests and QA
- debitmydata/debitmydata#14604 Add test and refactor `feature_block.py` (sanket1729)
- debitmydata/debitmydata#17556 Change `feature_config_args.py` not to rely on strange regtest=0 behavior (ryanofsky)
- debitmydata/debitmydata#18795 wallet issue with orphaned rewards (domob1812)
- debitmydata/debitmydata#18847 compressor: Use a prevector in CompressScript serialization (jb55)
- debitmydata/debitmydata#19259 fuzz: Add fuzzing harness for LoadMempool(…) and DumpMempool(…) (practicalswift)
- debitmydata/debitmydata#19315 Allow outbound & block-relay-only connections in functional tests. (amitiuttarwar)
- debitmydata/debitmydata#19698 Apply strict verification flags for transaction tests and assert backwards compatibility (glozow)
- debitmydata/debitmydata#19801 Check for all possible `OP_CLTV` fail reasons in `feature_cltv.py` (BIP 65) (theStack)
- debitmydata/debitmydata#19893 Remove or explain syncwithvalidationinterfacequeue (MarcoFalke)
- debitmydata/debitmydata#19972 fuzz: Add fuzzing harness for node eviction logic (practicalswift)
- debitmydata/debitmydata#19982 Fix inconsistent lock order in `wallet_tests/CreateWallet` (hebasto)
- debitmydata/debitmydata#20000 Fix creation of "std::string"s with \0s (vasild)
- debitmydata/debitmydata#20047 Use `wait_for_{block,header}` helpers in `p2p_fingerprint.py` (theStack)
- debitmydata/debitmydata#20171 Add functional test `test_txid_inv_delay` (ariard)
- debitmydata/debitmydata#20189 Switch to BIP341's suggested scheme for outputs without script (sipa)
- debitmydata/debitmydata#20248 Fix length of R check in `key_signature_tests` (dgpv)
- debitmydata/debitmydata#20276, debitmydata/debitmydata#20385, debitmydata/debitmydata#20688, debitmydata/debitmydata#20692 Run various mempool tests even with wallet disabled (mjdietzx)
- debitmydata/debitmydata#20323 Create or use existing properly initialized NodeContexts (dongcarl)
- debitmydata/debitmydata#20354 Add `feature_taproot.py --previous_release` (MarcoFalke)
- debitmydata/debitmydata#20370 fuzz: Version handshake (MarcoFalke)
- debitmydata/debitmydata#20377 fuzz: Fill various small fuzzing gaps (practicalswift)
- debitmydata/debitmydata#20425 fuzz: Make CAddrMan fuzzing harness deterministic (practicalswift)
- debitmydata/debitmydata#20430 Sanitizers: Add suppression for unsigned-integer-overflow in libstdc++ (jonasschnelli)
- debitmydata/debitmydata#20437 fuzz: Avoid time-based "non-determinism" in fuzzing harnesses by using mocked GetTime() (practicalswift)
- debitmydata/debitmydata#20458 Add `is_bdb_compiled` helper (Sjors)
- debitmydata/debitmydata#20466 Fix intermittent `p2p_fingerprint` issue (MarcoFalke)
- debitmydata/debitmydata#20472 Add testing of ParseInt/ParseUInt edge cases with leading +/-/0:s (practicalswift)
- debitmydata/debitmydata#20507 sync: print proper lock order location when double lock is detected (vasild)
- debitmydata/debitmydata#20522 Fix sync issue in `disconnect_p2ps` (amitiuttarwar)
- debitmydata/debitmydata#20524 Move `MIN_VERSION_SUPPORTED` to p2p.py (jnewbery)
- debitmydata/debitmydata#20540 Fix `wallet_multiwallet` issue on windows (MarcoFalke)
- debitmydata/debitmydata#20560 fuzz: Link all targets once (MarcoFalke)
- debitmydata/debitmydata#20567 Add option to git-subtree-check to do full check, add help (laanwj)
- debitmydata/debitmydata#20569 Fix intermittent `wallet_multiwallet` issue with `got_loading_error` (MarcoFalke)
- debitmydata/debitmydata#20613 Use Popen.wait instead of RPC in `assert_start_raises_init_error` (MarcoFalke)
- debitmydata/debitmydata#20663 fuzz: Hide `script_assets_test_minimizer` (MarcoFalke)
- debitmydata/debitmydata#20674 fuzz: Call SendMessages after ProcessMessage to increase coverage (MarcoFalke)
- debitmydata/debitmydata#20683 Fix restart node race (MarcoFalke)
- debitmydata/debitmydata#20686 fuzz: replace CNode code with fuzz/util.h::ConsumeNode() (jonatack)
- debitmydata/debitmydata#20733 Inline non-member functions with body in fuzzing headers (pstratem)
- debitmydata/debitmydata#20737 Add missing assignment in `mempool_resurrect.py` (MarcoFalke)
- debitmydata/debitmydata#20745 Correct `epoll_ctl` data race suppression (hebasto)
- debitmydata/debitmydata#20748 Add race:SendZmqMessage tsan suppression (MarcoFalke)
- debitmydata/debitmydata#20760 Set correct nValue for multi-op-return policy check (MarcoFalke)
- debitmydata/debitmydata#20761 fuzz: Check that `NULL_DATA` is unspendable (MarcoFalke)
- debitmydata/debitmydata#20765 fuzz: Check that certain script TxoutType are nonstandard (mjdietzx)
- debitmydata/debitmydata#20772 fuzz: Bolster ExtractDestination(s) checks (mjdietzx)
- debitmydata/debitmydata#20789 fuzz: Rework strong and weak net enum fuzzing (MarcoFalke)
- debitmydata/debitmydata#20828 fuzz: Introduce CallOneOf helper to replace switch-case (MarcoFalke)
- debitmydata/debitmydata#20839 fuzz: Avoid extraneous copy of input data, using Span<> (MarcoFalke)
- debitmydata/debitmydata#20844 Add sanitizer suppressions for AMD EPYC CPUs (MarcoFalke)
- debitmydata/debitmydata#20857 Update documentation in `feature_csv_activation.py` (PiRK)
- debitmydata/debitmydata#20876 Replace getmempoolentry with testmempoolaccept in MiniWallet (MarcoFalke)
- debitmydata/debitmydata#20881 fuzz: net permission flags in net processing (MarcoFalke)
- debitmydata/debitmydata#20882 fuzz: Add missing muhash registration (MarcoFalke)
- debitmydata/debitmydata#20908 fuzz: Use mocktime in `process_message*` fuzz targets (MarcoFalke)
- debitmydata/debitmydata#20915 fuzz: Fail if message type is not fuzzed (MarcoFalke)
- debitmydata/debitmydata#20946 fuzz: Consolidate fuzzing TestingSetup initialization (dongcarl)
- debitmydata/debitmydata#20954 Declare `nodes` type `in test_framework.py` (kiminuo)
- debitmydata/debitmydata#20955 Fix `get_previous_releases.py` for aarch64 (MarcoFalke)
- debitmydata/debitmydata#20969 check that getblockfilter RPC fails without block filter index (theStack)
- debitmydata/debitmydata#20971 Work around libFuzzer deadlock (MarcoFalke)
- debitmydata/debitmydata#20993 Store subversion (user agent) as string in `msg_version` (theStack)
- debitmydata/debitmydata#20995 fuzz: Avoid initializing version to less than `MIN_PEER_PROTO_VERSION` (MarcoFalke)
- debitmydata/debitmydata#20998 Fix BlockToJsonVerbose benchmark (martinus)
- debitmydata/debitmydata#21003 Move MakeNoLogFileContext to `libtest_util`, and use it in bench (MarcoFalke)
- debitmydata/debitmydata#21008 Fix zmq test flakiness, improve speed (theStack)
- debitmydata/debitmydata#21023 fuzz: Disable shuffle when merge=1 (MarcoFalke)
- debitmydata/debitmydata#21037 fuzz: Avoid designated initialization (C++20) in fuzz tests (practicalswift)
- debitmydata/debitmydata#21042 doc, test: Improve `setup_clean_chain` documentation (fjahr)
- debitmydata/debitmydata#21080 fuzz: Configure check for main function (take 2) (MarcoFalke)
- debitmydata/debitmydata#21084 Fix timeout decrease in `feature_assumevalid` (brunoerg)
- debitmydata/debitmydata#21096 Re-add dead code detection (flack)
- debitmydata/debitmydata#21100 Remove unused function `xor_bytes` (theStack)
- debitmydata/debitmydata#21115 Fix Windows cross build (hebasto)
- debitmydata/debitmydata#21117 Remove `assert_blockchain_height` (MarcoFalke)
- debitmydata/debitmydata#21121 Small unit test improvements, including helper to make mempool transaction (amitiuttarwar)
- debitmydata/debitmydata#21124 Remove unnecessary assignment in bdb (brunoerg)
- debitmydata/debitmydata#21125 Change `BOOST_CHECK` to `BOOST_CHECK_EQUAL` for paths (kiminuo)
- debitmydata/debitmydata#21142, debitmydata/debitmydata#21512 fuzz: Add `tx_pool` fuzz target (MarcoFalke)
- debitmydata/debitmydata#21165 Use mocktime in `test_seed_peers` (dhruv)
- debitmydata/debitmydata#21169 fuzz: Add RPC interface fuzzing. Increase fuzzing coverage from 65% to 70% (practicalswift)
- debitmydata/debitmydata#21170 bench: Add benchmark to write json into a string (martinus)
- debitmydata/debitmydata#21178 Run `mempool_reorg.py` even with wallet disabled (DariusParvin)
- debitmydata/debitmydata#21185 fuzz: Remove expensive and redundant muhash from crypto fuzz target (MarcoFalke)
- debitmydata/debitmydata#21200 Speed up `rpc_blockchain.py` by removing miniwallet.generate() (MarcoFalke)
- debitmydata/debitmydata#21211 Move `P2WSH_OP_TRUE` to shared test library (MarcoFalke)
- debitmydata/debitmydata#21228 Avoid comparision of integers with different signs (jonasschnelli)
- debitmydata/debitmydata#21230 Fix `NODE_NETWORK_LIMITED_MIN_BLOCKS` disconnection (MarcoFalke)
- debitmydata/debitmydata#21252 Add missing wait for sync to `feature_blockfilterindex_prune` (MarcoFalke)
- debitmydata/debitmydata#21254 Avoid connecting to real network when running tests (MarcoFalke)
- debitmydata/debitmydata#21264 fuzz: Two scripted diff renames (MarcoFalke)
- debitmydata/debitmydata#21280 Bug fix in `transaction_tests` (glozow)
- debitmydata/debitmydata#21293 Replace accidentally placed bit-OR with logical-OR (hebasto)
- debitmydata/debitmydata#21297 `feature_blockfilterindex_prune.py` improvements (jonatack)
- debitmydata/debitmydata#21310 zmq test: fix sync-up by matching notification to generated block (theStack)
- debitmydata/debitmydata#21334 Additional BIP9 tests (Sjors)
- debitmydata/debitmydata#21338 Add functional test for anchors.dat (brunoerg)
- debitmydata/debitmydata#21345 Bring `p2p_leak.py` up to date (mzumsande)
- debitmydata/debitmydata#21357 Unconditionally check for fRelay field in test framework (jarolrod)
- debitmydata/debitmydata#21358 fuzz: Add missing include (`test/util/setup_common.h`) (MarcoFalke)
- debitmydata/debitmydata#21371 fuzz: fix gcc Woverloaded-virtual build warnings (jonatack)
- debitmydata/debitmydata#21373 Generate fewer blocks in `feature_nulldummy` to fix timeouts, speed up (jonatack)
- debitmydata/debitmydata#21390 Test improvements for UTXO set hash tests (fjahr)
- debitmydata/debitmydata#21410 increase `rpc_timeout` for fundrawtx `test_transaction_too_large` (jonatack)
- debitmydata/debitmydata#21411 add logging, reduce blocks, move `sync_all` in `wallet_` groups (jonatack)
- debitmydata/debitmydata#21438 Add ParseUInt8() test coverage (jonatack)
- debitmydata/debitmydata#21443 fuzz: Implement `fuzzed_dns_lookup_function` as a lambda (practicalswift)
- debitmydata/debitmydata#21445 cirrus: Use SSD cluster for speedup (MarcoFalke)
- debitmydata/debitmydata#21477 Add test for CNetAddr::ToString IPv6 address formatting (RFC 5952) (practicalswift)
- debitmydata/debitmydata#21487 fuzz: Use ConsumeWeakEnum in addrman for service flags (MarcoFalke)
- debitmydata/debitmydata#21488 Add ParseUInt16() unit test and fuzz coverage (jonatack)
- debitmydata/debitmydata#21491 test: remove duplicate assertions in util_tests (jonatack)
- debitmydata/debitmydata#21522 fuzz: Use PickValue where possible (MarcoFalke)
- debitmydata/debitmydata#21531 remove qt byteswap compattests (fanquake)
- debitmydata/debitmydata#21557 small cleanup in RPCNestedTests tests (fanquake)
- debitmydata/debitmydata#21586 Add missing suppression for signed-integer-overflow:txmempool.cpp (MarcoFalke)
- debitmydata/debitmydata#21592 Remove option to make TestChain100Setup non-deterministic (MarcoFalke)
- debitmydata/debitmydata#21597 Document `race:validation_chainstatemanager_tests` suppression (MarcoFalke)
- debitmydata/debitmydata#21599 Replace file level integer overflow suppression with function level suppression (practicalswift)
- debitmydata/debitmydata#21604 Document why no symbol names can be used for suppressions (MarcoFalke)
- debitmydata/debitmydata#21606 fuzz: Extend psbt fuzz target a bit (MarcoFalke)
- debitmydata/debitmydata#21617 fuzz: Fix uninitialized read in i2p test (MarcoFalke)
- debitmydata/debitmydata#21630 fuzz: split FuzzedSock interface and implementation (vasild)
- debitmydata/debitmydata#21634 Skip SQLite fsyncs while testing (achow101)
- debitmydata/debitmydata#21669 Remove spurious double lock tsan suppressions by bumping to clang-12 (MarcoFalke)
- debitmydata/debitmydata#21676 Use mocktime to avoid intermittent failure in `rpc_tests` (MarcoFalke)
- debitmydata/debitmydata#21677 fuzz: Avoid use of low file descriptor ids (which may be in use) in FuzzedSock (practicalswift)
- debitmydata/debitmydata#21678 Fix TestPotentialDeadLockDetected suppression (hebasto)
- debitmydata/debitmydata#21689 Remove intermittently failing and not very meaningful `BOOST_CHECK` in `cnetaddr_basic` (practicalswift)
- debitmydata/debitmydata#21691 Check that no versionbits are re-used (MarcoFalke)
- debitmydata/debitmydata#21707 Extend functional tests for addr relay (mzumsande)
- debitmydata/debitmydata#21712 Test default `include_mempool` value of gettxout (promag)
- debitmydata/debitmydata#21738 Use clang-12 for ASAN, Add missing suppression (MarcoFalke)
- debitmydata/debitmydata#21740 add new python linter to check file names and permissions (windsok)
- debitmydata/debitmydata#21749 Bump shellcheck version (hebasto)
- debitmydata/debitmydata#21754 Run `feature_cltv` with MiniWallet (MarcoFalke)
- debitmydata/debitmydata#21762 Speed up `mempool_spend_coinbase.py` (MarcoFalke)
- debitmydata/debitmydata#21773 fuzz: Ensure prevout is consensus-valid (MarcoFalke)
- debitmydata/debitmydata#21777 Fix `feature_notifications.py` intermittent issue (MarcoFalke)
- debitmydata/debitmydata#21785 Fix intermittent issue in `p2p_addr_relay.py` (MarcoFalke)
- debitmydata/debitmydata#21787 Fix off-by-ones in `rpc_fundrawtransaction` assertions (jonatack)
- debitmydata/debitmydata#21792 Fix intermittent issue in `p2p_segwit.py` (MarcoFalke)
- debitmydata/debitmydata#21795 fuzz: Terminate immediately if a fuzzing harness tries to perform a DNS lookup (belt and suspenders) (practicalswift)
- debitmydata/debitmydata#21798 fuzz: Create a block template in `tx_pool` targets (MarcoFalke)
- debitmydata/debitmydata#21804 Speed up `p2p_segwit.py` (jnewbery)
- debitmydata/debitmydata#21810 fuzz: Various RPC fuzzer follow-ups (practicalswift)
- debitmydata/debitmydata#21814 Fix `feature_config_args.py` intermittent issue (MarcoFalke)
- debitmydata/debitmydata#21821 Add missing test for empty P2WSH redeem (MarcoFalke)
- debitmydata/debitmydata#21822 Resolve bug in `interface_debitmydata_cli.py` (klementtan)
- debitmydata/debitmydata#21846 fuzz: Add `-fsanitize=integer` suppression needed for RPC fuzzer (`generateblock`) (practicalswift)
- debitmydata/debitmydata#21849 fuzz: Limit toxic test globals to their respective scope (MarcoFalke)
- debitmydata/debitmydata#21867 use MiniWallet for `p2p_blocksonly.py` (theStack)
- debitmydata/debitmydata#21873 minor fixes & improvements for files linter test (windsok)
- debitmydata/debitmydata#21874 fuzz: Add `WRITE_ALL_FUZZ_TARGETS_AND_ABORT` (MarcoFalke)
- debitmydata/debitmydata#21884 fuzz: Remove unused --enable-danger-fuzz-link-all option (MarcoFalke)
- debitmydata/debitmydata#21890 fuzz: Limit ParseISO8601DateTime fuzzing to 32-bit (MarcoFalke)
- debitmydata/debitmydata#21891 fuzz: Remove strprintf test cases that are known to fail (MarcoFalke)
- debitmydata/debitmydata#21892 fuzz: Avoid excessively large min fee rate in `tx_pool` (MarcoFalke)
- debitmydata/debitmydata#21895 Add TSA annotations to the WorkQueue class members (hebasto)
- debitmydata/debitmydata#21900 use MiniWallet for `feature_csv_activation.py` (theStack)
- debitmydata/debitmydata#21909 fuzz: Limit max insertions in timedata fuzz test (MarcoFalke)
- debitmydata/debitmydata#21922 fuzz: Avoid timeout in EncodeBase58 (MarcoFalke)
- debitmydata/debitmydata#21927 fuzz: Run const CScript member functions only once (MarcoFalke)
- debitmydata/debitmydata#21929 fuzz: Remove incorrect float round-trip serialization test (MarcoFalke)
- debitmydata/debitmydata#21936 fuzz: Terminate immediately if a fuzzing harness tries to create a TCP socket (belt and suspenders) (practicalswift)
- debitmydata/debitmydata#21941 fuzz: Call const member functions in addrman fuzz test only once (MarcoFalke)
- debitmydata/debitmydata#21945 add P2PK support to MiniWallet (theStack)
- debitmydata/debitmydata#21948 Fix off-by-one in mockscheduler test RPC (MarcoFalke)
- debitmydata/debitmydata#21953 fuzz: Add `utxo_snapshot` target (MarcoFalke)
- debitmydata/debitmydata#21970 fuzz: Add missing CheckTransaction before CheckTxInputs (MarcoFalke)
- debitmydata/debitmydata#21989 Use `COINBASE_MATURITY` in functional tests (kiminuo)
- debitmydata/debitmydata#22003 Add thread safety annotations (ajtowns)
- debitmydata/debitmydata#22004 fuzz: Speed up transaction fuzz target (MarcoFalke)
- debitmydata/debitmydata#22005 fuzz: Speed up banman fuzz target (MarcoFalke)
- debitmydata/debitmydata#22029 [fuzz] Improve transport deserialization fuzz test coverage (dhruv)
- debitmydata/debitmydata#22048 MiniWallet: introduce enum type for output mode (theStack)
- debitmydata/debitmydata#22057 use MiniWallet (P2PK mode) for `feature_dersig.py` (theStack)
- debitmydata/debitmydata#22065 Mark `CheckTxInputs` `[[nodiscard]]`. Avoid UUM in fuzzing harness `coins_view` (practicalswift)
- debitmydata/debitmydata#22069 fuzz: don't try and use fopencookie() when building for Android (fanquake)
- debitmydata/debitmydata#22082 update nanobench from release 4.0.0 to 4.3.4 (martinus)
- debitmydata/debitmydata#22086 remove BasicTestingSetup from unit tests that don't need it (fanquake)
- debitmydata/debitmydata#22089 MiniWallet: fix fee calculation for P2PK and check tx vsize (theStack)
- debitmydata/debitmydata#21107, debitmydata/debitmydata#22092 Convert documentation into type annotations (fanquake)
- debitmydata/debitmydata#22095 Additional BIP32 test vector for hardened derivation with leading zeros (kristapsk)
- debitmydata/debitmydata#22103 Fix IPv6 check on BSD systems (n-thumann)
- debitmydata/debitmydata#22118 check anchors.dat when node starts for the first time (brunoerg)
- debitmydata/debitmydata#22120 `p2p_invalid_block`: Check that a block rejected due to too-new tim… (willcl-ark)
- debitmydata/debitmydata#22153 Fix `p2p_leak.py` intermittent failure (mzumsande)
- debitmydata/debitmydata#22169 p2p, rpc, fuzz: various tiny follow-ups (jonatack)
- debitmydata/debitmydata#22176 Correct outstanding -Werror=sign-compare errors (Empact)
- debitmydata/debitmydata#22180 fuzz: Increase branch coverage of the float fuzz target (MarcoFalke)
- debitmydata/debitmydata#22187 Add `sync_blocks` in `wallet_orphanedreward.py` (domob1812)
- debitmydata/debitmydata#22201 Fix TestShell to allow running in Jupyter Notebook (josibake)
- debitmydata/debitmydata#22202 Add temporary coinstats suppressions (MarcoFalke)
- debitmydata/debitmydata#22203 Use ConnmanTestMsg from test lib in `denialofservice_tests` (MarcoFalke)
- debitmydata/debitmydata#22210 Use MiniWallet in `test_no_inherited_signaling` RBF test (MarcoFalke)
- debitmydata/debitmydata#22224 Update msvc and appveyor builds to use Qt5.12.11 binaries (sipsorcery)
- debitmydata/debitmydata#22249 Kill process group to avoid dangling processes when using `--failfast` (S3RK)
- debitmydata/debitmydata#22267 fuzz: Speed up crypto fuzz target (MarcoFalke)
- debitmydata/debitmydata#22270 Add debitmydata-util tests (+refactors) (MarcoFalke)
- debitmydata/debitmydata#22271 fuzz: Assert roundtrip equality for `CPubKey` (theStack)
- debitmydata/debitmydata#22279 fuzz: add missing ECCVerifyHandle to `base_encode_decode` (apoelstra)
- debitmydata/debitmydata#22292 bench, doc: benchmarking updates and fixups (jonatack)
- debitmydata/debitmydata#22306 Improvements to `p2p_addr_relay.py` (amitiuttarwar)
- debitmydata/debitmydata#22310 Add functional test for replacement relay fee check (ariard)
- debitmydata/debitmydata#22311 Add missing syncwithvalidationinterfacequeue in `p2p_blockfilters` (MarcoFalke)
- debitmydata/debitmydata#22313 Add missing `sync_all` to `feature_coinstatsindex` (MarcoFalke)
- debitmydata/debitmydata#22322 fuzz: Check banman roundtrip (MarcoFalke)
- debitmydata/debitmydata#22363 Use `script_util` helpers for creating P2{PKH,SH,WPKH,WSH} scripts (theStack)
- debitmydata/debitmydata#22399 fuzz: Rework CTxDestination fuzzing (MarcoFalke)
- debitmydata/debitmydata#22408 add tests for `bad-txns-prevout-null` reject reason (theStack)
- debitmydata/debitmydata#22445 fuzz: Move implementations of non-template fuzz helpers from util.h to util.cpp (sriramdvt)
- debitmydata/debitmydata#22446 Fix `wallet_listdescriptors.py` if bdb is not compiled (hebasto)
- debitmydata/debitmydata#22447 Whitelist `rpc_rawtransaction` peers to speed up tests (jonatack)
- debitmydata/debitmydata#22742 Use proper target in `do_fund_send` (S3RK)

### Miscellaneous
- debitmydata/debitmydata#19337 sync: Detect double lock from the same thread (vasild)
- debitmydata/debitmydata#19809 log: Prefix log messages with function name and source code location if -logsourcelocations is set (practicalswift)
- debitmydata/debitmydata#19866 eBPF Linux tracepoints (jb55)
- debitmydata/debitmydata#20024 init: Fix incorrect warning "Reducing -maxconnections from N to N-1, because of system limitations" (practicalswift)
- debitmydata/debitmydata#20145 contrib: Add getcoins.py script to get coins from (signet) faucet (kallewoof)
- debitmydata/debitmydata#20255 util: Add assume() identity function (MarcoFalke)
- debitmydata/debitmydata#20288 script, doc: Contrib/seeds updates (jonatack)
- debitmydata/debitmydata#20358 src/randomenv.cpp: Fix build on uclibc (ffontaine)
- debitmydata/debitmydata#20406 util: Avoid invalid integer negation in formatmoney and valuefromamount (practicalswift)
- debitmydata/debitmydata#20434 contrib: Parse elf directly for symbol and security checks (laanwj)
- debitmydata/debitmydata#20451 lint: Run mypy over contrib/devtools (fanquake)
- debitmydata/debitmydata#20476 contrib: Add test for elf symbol-check (laanwj)
- debitmydata/debitmydata#20530 lint: Update cppcheck linter to c++17 and improve explicit usage (fjahr)
- debitmydata/debitmydata#20589 log: Clarify that failure to read/write `fee_estimates.dat` is non-fatal (MarcoFalke)
- debitmydata/debitmydata#20602 util: Allow use of c++14 chrono literals (MarcoFalke)
- debitmydata/debitmydata#20605 init: Signal-safe instant shutdown (laanwj)
- debitmydata/debitmydata#20608 contrib: Add symbol check test for PE binaries (fanquake)
- debitmydata/debitmydata#20689 contrib: Replace binary verification script verify.sh with python rewrite (theStack)
- debitmydata/debitmydata#20715 util: Add argsmanager::getcommand() and use it in debitmydata-wallet (MarcoFalke)
- debitmydata/debitmydata#20735 script: Remove outdated extract-osx-sdk.sh (hebasto)
- debitmydata/debitmydata#20817 lint: Update list of spelling linter false positives, bump to codespell 2.0.0 (theStack)
- debitmydata/debitmydata#20884 script: Improve robustness of debitmydatad.service on startup (hebasto)
- debitmydata/debitmydata#20906 contrib: Embed c++11 patch in `install_db4.sh` (gruve-p)
- debitmydata/debitmydata#21004 contrib: Fix docker args conditional in gitian-build (setpill)
- debitmydata/debitmydata#21007 debitmydatad: Add -daemonwait option to wait for initialization (laanwj)
- debitmydata/debitmydata#21041 log: Move "Pre-allocating up to position 0x[…] in […].dat" log message to debug category (practicalswift)
- debitmydata/debitmydata#21059 Drop boost/preprocessor dependencies (hebasto)
- debitmydata/debitmydata#21087 guix: Passthrough `BASE_CACHE` into container (dongcarl)
- debitmydata/debitmydata#21088 guix: Jump forwards in time-machine and adapt (dongcarl)
- debitmydata/debitmydata#21089 guix: Add support for powerpc64{,le} (dongcarl)
- debitmydata/debitmydata#21110 util: Remove boost `posix_time` usage from `gettime*` (fanquake)
- debitmydata/debitmydata#21111 Improve OpenRC initscript (parazyd)
- debitmydata/debitmydata#21123 code style: Add EditorConfig file (kiminuo)
- debitmydata/debitmydata#21173 util: Faster hexstr => 13% faster blocktojson (martinus)
- debitmydata/debitmydata#21221 tools: Allow argument/parameter bin packing in clang-format (jnewbery)
- debitmydata/debitmydata#21244 Move GetDataDir to ArgsManager (kiminuo)
- debitmydata/debitmydata#21255 contrib: Run test-symbol-check for risc-v (fanquake)
- debitmydata/debitmydata#21271 guix: Explicitly set umask in build container (dongcarl)
- debitmydata/debitmydata#21300 script: Add explanatory comment to tc.sh (dscotese)
- debitmydata/debitmydata#21317 util: Make assume() usable as unary expression (MarcoFalke)
- debitmydata/debitmydata#21336 Make .gitignore ignore src/test/fuzz/fuzz.exe (hebasto)
- debitmydata/debitmydata#21337 guix: Update darwin native packages dependencies (hebasto)
- debitmydata/debitmydata#21405 compat: remove memcpy -> memmove backwards compatibility alias (fanquake)
- debitmydata/debitmydata#21418 contrib: Make systemd invoke dependencies only when ready (laanwj)
- debitmydata/debitmydata#21447 Always add -daemonwait to known command line arguments (hebasto)
- debitmydata/debitmydata#21471 bugfix: Fix `bech32_encode` calls in `gen_key_io_test_vectors.py` (sipa)
- debitmydata/debitmydata#21615 script: Add trusted key for hebasto (hebasto)
- debitmydata/debitmydata#21664 contrib: Use lief for macos and windows symbol & security checks (fanquake)
- debitmydata/debitmydata#21695 contrib: Remove no longer used contrib/debitmydata-qt.pro (hebasto)
- debitmydata/debitmydata#21711 guix: Add full installation and usage documentation (dongcarl)
- debitmydata/debitmydata#21799 guix: Use `gcc-8` across the board (dongcarl)
- debitmydata/debitmydata#21802 Avoid UB in util/asmap (advance a dereferenceable iterator outside its valid range) (MarcoFalke)
- debitmydata/debitmydata#21823 script: Update reviewers (jonatack)
- debitmydata/debitmydata#21850 Remove `GetDataDir(net_specific)` function (kiminuo)
- debitmydata/debitmydata#21871 scripts: Add checks for minimum required os versions (fanquake)
- debitmydata/debitmydata#21966 Remove double serialization; use software encoder for fee estimation (sipa)
- debitmydata/debitmydata#22060 contrib: Add torv3 seed nodes for testnet, drop v2 ones (laanwj)
- debitmydata/debitmydata#22244 devtools: Correctly extract symbol versions in symbol-check (laanwj)
- debitmydata/debitmydata#22533 guix/build: Remove vestigial SKIPATTEST.TAG (dongcarl)
- debitmydata/debitmydata#22643 guix-verify: Non-zero exit code when anything fails (dongcarl)
- debitmydata/debitmydata#22654 guix: Don't include directory name in SHA256SUMS (achow101)

### Documentation
- debitmydata/debitmydata#15451 clarify getdata limit after #14897 (HashUnlimited)
- debitmydata/debitmydata#15545 Explain why CheckBlock() is called before AcceptBlock (Sjors)
- debitmydata/debitmydata#17350 Add developer documentation to isminetype (HAOYUatHZ)
- debitmydata/debitmydata#17934 Use `CONFIG_SITE` variable instead of --prefix option (hebasto)
- debitmydata/debitmydata#18030 Coin::IsSpent() can also mean never existed (Sjors)
- debitmydata/debitmydata#18096 IsFinalTx comment about nSequence & `OP_CLTV` (nothingmuch)
- debitmydata/debitmydata#18568 Clarify developer notes about constant naming (ryanofsky)
- debitmydata/debitmydata#19961 doc: tor.md updates (jonatack)
- debitmydata/debitmydata#19968 Clarify CRollingBloomFilter size estimate (robot-dreams)
- debitmydata/debitmydata#20200 Rename CODEOWNERS to REVIEWERS (adamjonas)
- debitmydata/debitmydata#20329 docs/descriptors.md: Remove hardened marker in the path after xpub (dgpv)
- debitmydata/debitmydata#20380 Add instructions on how to fuzz the P2P layer using Honggfuzz NetDriver (practicalswift)
- debitmydata/debitmydata#20414 Remove generated manual pages from master branch (laanwj)
- debitmydata/debitmydata#20473 Document current boost dependency as 1.71.0 (laanwj)
- debitmydata/debitmydata#20512 Add bash as an OpenBSD dependency (emilengler)
- debitmydata/debitmydata#20568 Use FeeModes doc helper in estimatesmartfee (MarcoFalke)
- debitmydata/debitmydata#20577 libconsensus: add missing error code description, fix NDebitMyData link (theStack)
- debitmydata/debitmydata#20587 Tidy up Tor doc (more stringent) (wodry)
- debitmydata/debitmydata#20592 Update wtxidrelay documentation per BIP339 (jonatack)
- debitmydata/debitmydata#20601 Update for FreeBSD 12.2, add GUI Build Instructions (jarolrod)
- debitmydata/debitmydata#20635 fix misleading comment about call to non-existing function (pox)
- debitmydata/debitmydata#20646 Refer to BIPs 339/155 in feature negotiation (jonatack)
- debitmydata/debitmydata#20653 Move addr relay comment in net to correct place (MarcoFalke)
- debitmydata/debitmydata#20677 Remove shouty enums in `net_processing` comments (sdaftuar)
- debitmydata/debitmydata#20741 Update 'Secure string handling' (prayank23)
- debitmydata/debitmydata#20757 tor.md and -onlynet help updates (jonatack)
- debitmydata/debitmydata#20829 Add -netinfo help (jonatack)
- debitmydata/debitmydata#20830 Update developer notes with signet (jonatack)
- debitmydata/debitmydata#20890 Add explicit macdeployqtplus dependencies install step (hebasto)
- debitmydata/debitmydata#20913 Add manual page generation for debitmydata-util (laanwj)
- debitmydata/debitmydata#20985 Add xorriso to macOS depends packages (fanquake)
- debitmydata/debitmydata#20986 Update developer notes to discourage very long lines (jnewbery)
- debitmydata/debitmydata#20987 Add instructions for generating RPC docs (ben-kaufman)
- debitmydata/debitmydata#21026 Document use of make-tag script to make tags (laanwj)
- debitmydata/debitmydata#21028 doc/bips: Add BIPs 43, 44, 49, and 84 (luke-jr)
- debitmydata/debitmydata#21049 Add release notes for listdescriptors RPC (S3RK)
- debitmydata/debitmydata#21060 More precise -debug and -debugexclude doc (wodry)
- debitmydata/debitmydata#21077 Clarify -timeout and -peertimeout config options (glozow)
- debitmydata/debitmydata#21105 Correctly identify script type (niftynei)
- debitmydata/debitmydata#21163 Guix is shipped in Debian and Ubuntu (MarcoFalke)
- debitmydata/debitmydata#21210 Rework internal and external links (MarcoFalke)
- debitmydata/debitmydata#21246 Correction for VerifyTaprootCommitment comments (roconnor-blockstream)
- debitmydata/debitmydata#21263 Clarify that squashing should happen before review (MarcoFalke)
- debitmydata/debitmydata#21323 guix, doc: Update default HOSTS value (hebasto)
- debitmydata/debitmydata#21324 Update build instructions for Fedora (hebasto)
- debitmydata/debitmydata#21343 Revamp macOS build doc (jarolrod)
- debitmydata/debitmydata#21346 install qt5 when building on macOS (fanquake)
- debitmydata/debitmydata#21384 doc: add signet to debitmydata.conf documentation (jonatack)
- debitmydata/debitmydata#21394 Improve comment about protected peers (amitiuttarwar)
- debitmydata/debitmydata#21398 Update fuzzing docs for afl-clang-lto (MarcoFalke)
- debitmydata/debitmydata#21444 net, doc: Doxygen updates and fixes in netbase.{h,cpp} (jonatack)
- debitmydata/debitmydata#21481 Tell howto install clang-format on Debian/Ubuntu (wodry)
- debitmydata/debitmydata#21567 Fix various misleading comments (glozow)
- debitmydata/debitmydata#21661 Fix name of script guix-build (Emzy)
- debitmydata/debitmydata#21672 Remove boostrap info from `GUIX_COMMON_FLAGS` doc (fanquake)
- debitmydata/debitmydata#21688 Note on SDK for macOS depends cross-compile (jarolrod)
- debitmydata/debitmydata#21709 Update reduce-memory.md and debitmydata.conf -maxconnections info (jonatack)
- debitmydata/debitmydata#21710 update helps for addnode rpc and -addnode/-maxconnections config options (jonatack)
- debitmydata/debitmydata#21752 Clarify that feerates are per virtual size (MarcoFalke)
- debitmydata/debitmydata#21811 Remove Visual Studio 2017 reference from readme (sipsorcery)
- debitmydata/debitmydata#21818 Fixup -coinstatsindex help, update debitmydata.conf and files.md (jonatack)
- debitmydata/debitmydata#21856 add OSS-Fuzz section to fuzzing.md doc (adamjonas)
- debitmydata/debitmydata#21912 Remove mention of priority estimation (MarcoFalke)
- debitmydata/debitmydata#21925 Update bips.md for 0.21.1 (MarcoFalke)
- debitmydata/debitmydata#21942 improve make with parallel jobs description (klementtan)
- debitmydata/debitmydata#21947 Fix OSS-Fuzz links (MarcoFalke)
- debitmydata/debitmydata#21988 note that brew installed qt is not supported (jarolrod)
- debitmydata/debitmydata#22056 describe in fuzzing.md how to reproduce a CI crash (jonatack)
- debitmydata/debitmydata#22080 add maxuploadtarget to debitmydata.conf example (jarolrod)
- debitmydata/debitmydata#22088 Improve note on choosing posix mingw32 (jarolrod)
- debitmydata/debitmydata#22109 Fix external links (IRC, …) (MarcoFalke)
- debitmydata/debitmydata#22121 Various validation doc fixups (MarcoFalke)
- debitmydata/debitmydata#22172 Update tor.md, release notes with removal of tor v2 support (jonatack)
- debitmydata/debitmydata#22204 Remove obsolete `okSafeMode` RPC guideline from developer notes (theStack)
- debitmydata/debitmydata#22208 Update `REVIEWERS` (practicalswift)
- debitmydata/debitmydata#22250 add basic I2P documentation (vasild)
- debitmydata/debitmydata#22296 Final merge of release notes snippets, mv to wiki (MarcoFalke)
- debitmydata/debitmydata#22335 recommend `--disable-external-signer` in OpenBSD build guide (theStack)
- debitmydata/debitmydata#22339 Document minimum required libc++ version (hebasto)
- debitmydata/debitmydata#22349 Repository IRC updates (jonatack)
- debitmydata/debitmydata#22360 Remove unused section from release process (MarcoFalke)
- debitmydata/debitmydata#22369 Add steps for Transifex to release process (jonatack)
- debitmydata/debitmydata#22393 Added info to debitmydata.conf doc (bliotti)
- debitmydata/debitmydata#22402 Install Rosetta on M1-macOS for qt in depends (hebasto)
- debitmydata/debitmydata#22432 Fix incorrect `testmempoolaccept` doc (glozow)
- debitmydata/debitmydata#22648 doc, test: improve i2p/tor docs and i2p reachable unit tests (jonatack)

Credits
=======

Thanks to everyone who directly contributed to this release:

- Aaron Clauson
- Adam Jonas
- amadeuszpawlik
- Amiti Uttarwar
- Andrew Chow
- Andrew Poelstra
- Anthony Towns
- Antoine Poinsot
- Antoine Riard
- apawlik
- apitko
- Ben Carman
- Ben Woosley
- benk10
- Bezdrighin
- Block Mechanic
- Brian Liotti
- Bruno Garcia
- Carl Dong
- Christian Decker
- coinforensics
- Cory Fields
- Dan Benjamin
- Daniel Kraft
- Darius Parvin
- Dhruv Mehta
- Dmitry Goncharov
- Dmitry Petukhov
- dplusplus1024
- dscotese
- Duncan Dean
- Elle Mouton
- Elliott Jin
- Emil Engler
- Ethan Heilman
- eugene
- Evan Klitzke
- Fabian Jahr
- Fabrice Fontaine
- fanquake
- fdov
- flack
- Fotis Koutoupas
- Fu Yong Quah
- fyquah
- glozow
- Gregory Sanders
- Guido Vranken
- Gunar C. Gessner
- h
- HAOYUatHZ
- Hennadii Stepanov
- Igor Cota
- Ikko Ashimine
- Ivan Metlushko
- jackielove4u
- James O'Beirne
- Jarol Rodriguez
- Joel Klabo
- John Newbery
- Jon Atack
- Jonas Schnelli
- João Barbosa
- Josiah Baker
- Karl-Johan Alm
- Kiminuo
- Klement Tan
- Kristaps Kaupe
- Larry Ruane
- lisa neigut
- Lucas Ontivero
- Luke Dashjr
- Maayan Keshet
- MarcoFalke
- Martin Ankerl
- Martin Zumsande
- Michael Dietz
- Michael Polzer
- Michael Tidwell
- Niklas Gögge
- nthumann
- Oliver Gugger
- parazyd
- Patrick Strateman
- Pavol Rusnak
- Peter Bushnell
- Pierre K
- Pieter Wuille
- PiRK
- pox
- practicalswift
- Prayank
- R E Broadley
- Rafael Sadowski
- randymcmillan
- Raul Siles
- Riccardo Spagni
- Russell O'Connor
- Russell Yanofsky
- S3RK
- saibato
- Samuel Dobson
- sanket1729
- Sawyer Billings
- Sebastian Falbesoner
- setpill
- sgulls
- sinetek
- Sjors Provoost
- Sriram
- Stephan Oeste
- Suhas Daftuar
- Sylvain Goumy
- t-bast
- Troy Giorshev
- Tushar Singla
- Tyler Chambers
- Uplab
- Vasil Dimov
- W. J. van der Laan
- willcl-ark
- William Bright
- William Casarin
- windsok
- wodry
- Yerzhan Mazhkenov
- Yuval Kogman
- Zero

As well as to everyone that helped with translations on
[Transifex](https://www.transifex.com/debitmydata/debitmydata/).
