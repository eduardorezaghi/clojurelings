(ns clojurelings.threading1
  (:require [clojure.test :refer [deftest is]]))

;; Thread-first `->` passes each result as the FIRST argument of the next call.
;; It reads top-to-bottom like a pipeline—perfect for map updates (`assoc`, `update`, `dissoc`).

;; TODO: Rewrite `upgrade-account` using `->`:
;; 1. Set `:tier` to `:pro`
;; 2. Increment `:credits` by 100
;; 3. Remove `:trial-ends`
(defn upgrade-account [account]
  (-> account
      ___))

;; Don't change the tests below!
(deftest thread-first-test
  (is (= {:id 1 :tier :pro :credits 150}
         (upgrade-account {:id 1 :tier :free :credits 50 :trial-ends "2026-01-01"}))))
