(ns clojurelings.quiz3
  (:require [clojure.test :refer [deftest is]]))

(defmulti apply-event (fn [_state event] (:type event)))

(defmethod apply-event :deposit [state {:keys [account amount]}]
  (update state account (fnil + 0) amount))

(defmethod apply-event :withdraw [state {:keys [account amount]}]
  (let [cur (get state account 0)]
    (when (< cur amount)
      (throw (ex-info "Overdraft" {:account account :balance cur :amount amount})))
    (assoc state account (- cur amount))))

(defn replay [events]
  (reduce apply-event {} events))

(defn make-ledger []
  (atom []))

(defn record! [ledger event]
  (swap! ledger (fn [events]
                  (let [next-events (conj events event)]
                    (replay next-events)
                    next-events))))

(deftest quiz3-event-sourced-ledger-test
  (let [ledger (make-ledger)]
    (record! ledger {:type :deposit  :account "ada" :amount 200})
    (record! ledger {:type :withdraw :account "ada" :amount 75})
    (record! ledger {:type :deposit  :account "bob" :amount 50})
    (is (= {"ada" 125 "bob" 50} (replay @ledger)))
    (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Overdraft"
                          (record! ledger {:type :withdraw :account "bob" :amount 60})))
    (is (= 3 (count @ledger)))
    (is (= {"ada" 125 "bob" 50} (replay @ledger)))))
