(ns clojurelings.spec2
  (:require [clojure.spec.alpha :as s]
            [clojure.test :refer [deftest is]]))

;; `s/keys` validates maps by key—allowing open maps (extra keys are fine!)
;; and supporting both namespaced (`:req`/`:opt`) and unqualified (`:req-un`/`:opt-un`) keys.

(s/def ::account-id (s/and string? seq))
(s/def ::amount-cents (s/and int? pos?))
(s/def ::currency #{:USD :EUR :BRL})
(s/def ::memo string?)

;; TODO: Define `::transfer` with required unqualified keys `::account-id`,
;; `::amount-cents`, `::currency` and optional unqualified key `::memo`.
(s/def ::transfer ___)

;; TODO: Return `{:ok tx}` if `tx` conforms to `::transfer`, otherwise
;; `{:error (s/explain-data ::transfer tx)}`.
(defn validate-transfer [tx]
  ___)

;; Don't change the tests below!
(deftest spec-maps-test
  (let [good {:account-id "acc-1" :amount-cents 500 :currency :USD}
        good-memo (assoc good :memo "coffee" :extra-key :ignored)
        bad {:account-id "acc-1" :amount-cents -5 :currency :USD}]
    (is (= {:ok good} (validate-transfer good)))
    (is (= {:ok good-memo} (validate-transfer good-memo)))
    (let [res (validate-transfer bad)]
      (is (contains? res :error))
      (is (some? (::s/problems (:error res)))))))
