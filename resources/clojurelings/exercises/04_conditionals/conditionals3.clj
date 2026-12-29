(ns clojurelings.conditionals3
  (:require [clojure.test :refer [deftest is]]))

;; `when` is like `if` with no else branch (returns `nil` when falsy).
;; `if-let` and `when-let` bind a value and branch on its truthiness.

;; TODO: Using `if-let`, return `(inc x)` if `(first coll)` is truthy,
;; otherwise return `:empty`.
(defn inc-first [coll]
  ___)

;; TODO: Using `when-let`, if `:email` is present in `user`, return
;; `(str "mailto:" email)`. Otherwise return `nil`.
(defn mailto-link [user]
  ___)

;; Don't change the tests below!
(deftest when-and-let-conditionals-test
  (is (= 8 (inc-first [7 8 9])))
  (is (= :empty (inc-first [])))
  (is (= "mailto:ada@bank.example" (mailto-link {:email "ada@bank.example"})))
  (is (nil? (mailto-link {:name "Ada"}))))
