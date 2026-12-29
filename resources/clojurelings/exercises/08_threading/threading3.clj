(ns clojurelings.threading3
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]))

;; Beyond `->` and `->>`:
;; - `some->` short-circuits and returns `nil` as soon as any step produces `nil`.
;; - `cond->` conditionally threads steps when their test is truthy.
;; - `comp`, `partial`, and `juxt` build new functions by composition.

;; TODO: Using `some->`, extract `(:city (:address user))`, trim it, and uppercase it
;; (returning `nil` safely if any step is `nil`).
(defn normalized-city [user]
  ___)

;; TODO: Using `cond->`, apply optional transformations to `s`:
;; - if `(:trim? opts)` -> `str/trim`
;; - if `(:upper? opts)` -> `str/upper-case`
(defn clean-text [s opts]
  ___)

;; TODO: Use `juxt` to return `[min-val max-val count-val]` of a non-empty vector `nums`.
(def stats
  ___)

;; Don't change the tests below!
(deftest advanced-threading-and-comp-test
  (is (= "RECIFE" (normalized-city {:address {:city "  recife "}})))
  (is (nil? (normalized-city {:address {}})))
  (is (nil? (normalized-city nil)))
  (is (= "HELLO" (clean-text "  hello  " {:trim? true :upper? true})))
  (is (= "  HELLO  " (clean-text "  hello  " {:upper? true})))
  (is (= [2 9 4] (stats [5 2 9 4]))))
