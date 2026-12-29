(ns clojurelings.namespaces2
  (:require [clojure.test :refer [deftest is]]))

;; `defn-` marks a function private (`:private true` on its var metadata).
;; Dynamic vars are declared with `^:dynamic` and conventionally named with
;; `*earmuffs*`; they can be temporarily rebound per-thread with `binding`.

;; TODO: Make `secret-helper` private using `defn-`.
(defn secret-helper [x]
  (* x 3))

(defn public-api [x]
  (inc (secret-helper x)))

;; TODO: Mark `*currency*` as dynamic so `binding` works in `with-currency`.
(def *currency* :USD)

(defn format-price [amount]
  (str (name *currency*) " " amount))

(defn format-in-currency [curr amount]
  (binding [*currency* curr]
    (format-price amount)))

;; Don't change the tests below!
(deftest private-and-dynamic-vars-test
  (is (true? (:private (meta #'secret-helper))))
  (is (= 13 (public-api 4)))
  (is (= "USD 100" (format-price 100)))
  (is (= "EUR 100" (format-in-currency :EUR 100)))
  (is (= "USD 100" (format-price 100))))
