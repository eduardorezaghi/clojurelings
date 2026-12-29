(ns clojurelings.polymorphism2
  (:require [clojure.test :refer [deftest is]]))

;; Protocols (`defprotocol`) provide fast type-based polymorphism AND solve the
;; Expression Problem: you can extend a protocol to types you don't own (even
;; `String`, `Long`, or `nil`) using `extend-type`!

;; TODO: Define protocol `Printable` with one method `(render [this])`.
(defprotocol Printable
  ___)

;; TODO: Extend `Printable` to:
;; - `String` -> `(str "str:" this)`
;; - `Long`   -> `(str "num:" this)`
;; - `nil`    -> `"empty"`

;; Don't change the tests below!
(deftest protocols-test
  (is (= "str:hello" (render "hello")))
  (is (= "num:42" (render 42)))
  (is (= "empty" (render nil))))
