(ns clojurelings.state1
  (:require [clojure.test :refer [deftest is]]))

;; Clojure separates VALUES (immutable data) from IDENTITIES (references to
;; successive values over time). The most common reference type is an `atom`,
;; updated atomically via compare-and-swap (`swap!`).

;; TODO: Create a counter atom initialized to `start`.
(defn make-counter [start]
  ___)

;; TODO: Increment the counter atom by `n` (default 1) using `swap!` and return the new value.
(defn inc-counter!
  ([c] (inc-counter! c 1))
  ([c n] ___))

;; TODO: Reset the counter atom to 0 using `reset!`.
(defn reset-counter! [c]
  ___)

;; Don't change the tests below!
(deftest atoms-test
  (let [c (make-counter 10)]
    (is (= 10 @c))
    (is (= 11 (inc-counter! c)))
    (is (= 16 (inc-counter! c 5)))
    (is (= 16 @c))
    (is (= 0 (reset-counter! c)))
    (is (= 0 @c))))
