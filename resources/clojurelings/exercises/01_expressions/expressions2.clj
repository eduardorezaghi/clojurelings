(ns clojurelings.expressions2
  (:require [clojure.test :refer [deftest is]]))

;; Clojure has rich literal types:
;; - Integers (`42`), floats (`3.14`), and exact ratios (`1/3`)
;; - Keywords (`:status`, `:USD`) — fast symbolic identifiers that evaluate to themselves
;; - Booleans (`true`, `false`) and `nil` (absence of a value)

;; TODO: Replace each `___` with the right literal or expression.
(def exact-sum (+ 1/3 ___))       ;; should equal 1/2 (exact ratio!)
(def currency ___)                ;; keyword for US dollars (:USD)
(def nothing ___)                 ;; absence of a value
(def is-ratio? (ratio? exact-sum))

;; Don't change the tests below!
(deftest literals-test
  (is (= 1/2 exact-sum))
  (is (true? is-ratio?))
  (is (= :USD currency))
  (is (keyword? currency))
  (is (nil? nothing)))
