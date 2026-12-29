(ns clojurelings.quiz3
  (:require [clojure.test :refer [deftest is]]))

;; Quiz 3 — Covers: Recursion, Errors, Polymorphism, State
;;
;; Build a tiny Event-Sourced Bank Ledger!
;; Instead of mutating balances in place, we store immutable events in an atom:
;;   {:type :deposit  :account "a1" :amount 100}
;;   {:type :withdraw :account "a1" :amount 40}
;; and derive the current state by folding events with a multimethod!

;; TODO: Define a multimethod `apply-event` dispatching on `(fn [_state event] (:type event))`:
;; - `:deposit`  -> adds `:amount` to `(get state (:account event) 0)`
;; - `:withdraw` -> subtracts `:amount`; if balance would go negative, throws
;;                  `(ex-info "Overdraft" {:account (:account event) :balance cur :amount amount})`
(defmulti apply-event (fn [_state event] (:type event)))

;; TODO: Implement `defmethod`s for `:deposit` and `:withdraw`.

;; TODO: Replay a sequence of `events` starting from `{}` using `reduce`.
(defn replay [events]
  ___)

;; TODO: Create a ledger atom starting with `[]` events, and implement `(record! ledger event)`:
;; validate by replaying `(conj @ledger event)` inside `swap!` (or before) so invalid
;; events throw `ex-info` and are NOT appended to the ledger!
(defn make-ledger []
  (atom []))

(defn record! [ledger event]
  ___)

;; Don't change the tests below!
(deftest quiz3-event-sourced-ledger-test
  (let [ledger (make-ledger)]
    (record! ledger {:type :deposit  :account "ada" :amount 200})
    (record! ledger {:type :withdraw :account "ada" :amount 75})
    (record! ledger {:type :deposit  :account "bob" :amount 50})
    (is (= {"ada" 125 "bob" 50} (replay @ledger)))
    (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Overdraft"
                          (record! ledger {:type :withdraw :account "bob" :amount 60})))
    ;; Failed event was NOT recorded!
    (is (= 3 (count @ledger)))
    (is (= {"ada" 125 "bob" 50} (replay @ledger)))))
