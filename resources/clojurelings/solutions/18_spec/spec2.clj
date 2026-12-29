(ns clojurelings.spec2
  (:require [clojure.spec.alpha :as s]
            [clojure.test :refer [deftest is]]))

(s/def ::account-id (s/and string? seq))
(s/def ::amount-cents (s/and int? pos?))
(s/def ::currency #{:USD :EUR :BRL})
(s/def ::memo string?)

(s/def ::transfer
  (s/keys :req-un [::account-id ::amount-cents ::currency]
          :opt-un [::memo]))

(defn validate-transfer [tx]
  (if (s/valid? ::transfer tx)
    {:ok tx}
    {:error (s/explain-data ::transfer tx)}))

(deftest spec-maps-test
  (let [good {:account-id "acc-1" :amount-cents 500 :currency :USD}
        good-memo (assoc good :memo "coffee" :extra-key :ignored)
        bad {:account-id "acc-1" :amount-cents -5 :currency :USD}]
    (is (= {:ok good} (validate-transfer good)))
    (is (= {:ok good-memo} (validate-transfer good-memo)))
    (let [res (validate-transfer bad)]
      (is (contains? res :error))
      (is (some? (::s/problems (:error res)))))))
