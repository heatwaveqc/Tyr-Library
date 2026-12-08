# Native observations, state and transactions

Owner-approved foundation-first pass 6, 2026-12-02; governance dee2d5a8214ae1cb92a7f90cf635801be538b9e5. Donor Tyr-Progression bfabe2dbf2aead93c84fada49fb9ff672853ac9a:
- compat/physiology/NativePhysiologyObservations.java (9a723f50236e5d93b6fce9af6833fe6b94f3ff4b)
- compat/physiology/NativePhysiologyPolicy.java (692061624674e9915f674a3021fe7f1ea970d75a)
- mxp/hooks/MxpReflect.java (e0d7dc177e41eded22da7336d22fb98344b00935)
- runtime/forms/ProviderFlags.java (561c42830dcb2709f39ff02f5d65526fb0b529f0)
- runtime/resources/ResourcePolicy.java (32252cc23a46152f7877ac398be80fc57865f33e)
- runtime/resources/ResourceState.java (bb93b3f99bfce7514611e131772aaab4441424e4)
- state/Wallet.java (dff7830dc253505bea3a88f1cee172d811ccbbe5)
- state/LedgerCodec.java (582939b926b39493cedf73158c27f151eac58d1b)
- state/PathDiscoveries.java (1c01289bc955198f1743226ba41364b56b0dfe72)
- core/ExperienceEconomy.java (dc3da4f545a2a0bb8efaf64f56cae921ec063042)
- mxp/core/CommittedDebit.java (8d4c9a4f5e77f4e2bf5cbe456f0a05238382c4ea)
- mxp/core/ObservedPayment.java (adbe8c8e8db4035df69ef85f4e339b640578923c)
- mxp/core/PaymentReceiptPolicy.java (bc9e5a2f81efd6f08e2a929aa4c2add411db8458)

Read-only native physiology facts (JAWR, Goety, Forbidden Magic, Dragon Survival) use exact reviewed provider-version families (including the TMM BUG-058 roster; see #4 / PR #40), missing=ABSENT, incompatible/unreadable=UNKNOWN, thread guard, species recognition and warning behavior. No admission, native writes or Path policy. OptionalReflection preserves existing nullable reflective lookup; callers must gate versions and interpret null; it is not an ABI validator. TickObservationCache is caller-thread-confined, uses scope identity and exact tick, explicit forget/clear. Progression owns cache lifecycle and compatibility policy.

IntegerBalanceBatch supplies ordered all-or-nothing pure state projection, capacity and entry limits supplied by consumer, saturating ADD for long extremes. No external effect rollback, concurrency control or crash durability. ReceiptHistory distinguishes bounded recent eviction from permanent claim refusal; receipt format, authority, history size and storage are consumer policy. MeasuredPayment preserves distinct fixed and ULP-tolerant settlement predicates; never used for exact integer currency transfers. StateCodecs retains existing decimal string/list-set wire encodings; ImmutableState handles defensive collection copy. No persisted keys/schema/version migration introduced: existing schema is pre-stable and no concrete migration required. Product must publish the complete validated state atomically in its own persistence boundary. No Economy mutation or promise of crash-safe multi-provider transactions.

Original TMM MIT notice retained. CI repair adds mapped test source-set dependencies using existing ModDevGradle API; no dependency version update, no test removal. Exact compile/test pending.
