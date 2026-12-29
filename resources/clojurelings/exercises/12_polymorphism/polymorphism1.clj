(ns clojurelings.polymorphism1
  (:require [clojure.test :refer [deftest is]]))

;; Multimethods (`defmulti` + `defmethod`) dispatch on ANY pure function of
;; the arguments—commonly a keyword like `:shape` or `:type`!

;; TODO: Define a multimethod `area` dispatching on `:shape` with methods for:
;; - `:rect`   `{:shape :rect :w w :h h}` -> `(* w h)`
;; - `:circle` `{:shape :circle :r r}`    -> `(* Math/PI r r)`
;; - `:default`                           -> `0`
(defmulti area ___)

;; TODO: Add `defmethod` implementations below.

;; Don't change the tests below!
(deftest multimethods-test
  (is (= 20 (area {:shape :rect :w 4 :h 5})))
  (is (< (Math/abs (- 78.5398 (area {:shape :circle :r 5}))) 0.01))
  (is (= 0 (area {:shape :triangle}))))
